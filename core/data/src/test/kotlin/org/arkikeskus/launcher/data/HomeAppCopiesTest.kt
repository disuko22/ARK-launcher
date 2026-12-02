package org.arkikeskus.launcher.data

import android.os.Process
import androidx.room.Room
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.arkikeskus.launcher.data.local.HomeItemDao
import org.arkikeskus.launcher.data.local.HomeItemEntity.Companion.HOME
import org.arkikeskus.launcher.data.local.LauncherDatabase
import org.arkikeskus.launcher.model.AppItem
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The same app can have several icons on the home screen: copies, told apart by [AppItem.instance]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HomeAppCopiesTest {

    private lateinit var db: LauncherDatabase
    private lateinit var dao: HomeItemDao
    private lateinit var repo: HomeLayoutRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), LauncherDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.homeItemDao()
        repo = HomeLayoutRepository(db, dao, FakeAppRowResolver())
    }

    @After
    fun tearDown() = db.close()

    private fun app(name: String) = AppItem("com.$name", "Main", Process.myUserHandle(), 0L, name)

    private suspend fun homeRows() = dao.getContainer(HOME)

    @Test
    fun addToHomeStillPlacesTheAppOnlyOnce() = runTest {
        repo.addToHome(app("a"), 4, 6)
        repo.addToHome(app("a"), 4, 6)

        assertThat(homeRows()).hasSize(1)
    }

    @Test
    fun addCopyToHomeMakesAnotherIconWithTheNextNumber() = runTest {
        val a = app("a")
        repo.addToHome(a, 4, 6)

        val first = repo.addCopyToHome(a, 4, 6)
        val second = repo.addCopyToHome(a, 4, 6)

        assertThat(first!!.instance).isEqualTo(1)
        assertThat(second!!.instance).isEqualTo(2)
        assertThat(homeRows().map { it.instance }).containsExactly(0, 1, 2)
        assertThat(homeRows().map { it.slotKey }.toSet()).hasSize(3)
    }

    @Test
    fun aDropFromTheDrawerOfAnAppAlreadyOnHomeMakesACopyAndLeavesTheOriginal() = runTest {
        val a = app("a")
        repo.addToHome(a, 4, 6)
        val original = homeRows().single()

        val result = repo.placeAt(a, 0, 3, 3, columns = 4, rows = 6, folderName = "Folder", copyIfPlaced = true)

        assertThat(result).isEqualTo(PlaceResult.Placed)
        assertThat(dao.getById(original.id)!!.let { it.cellX to it.cellY }).isEqualTo(original.cellX to original.cellY)
        val copy = dao.getAt(HOME, 0, 3, 3)!!
        assertThat(copy.instance).isEqualTo(1)
        assertThat(copy.key).isEqualTo(original.key)
    }

    @Test
    fun movingACopyLeavesTheOtherIconsOfTheAppWhereTheyAre() = runTest {
        val a = app("a")
        repo.addToHome(a, 4, 6)
        val copy = repo.addCopyToHome(a, 4, 6)!!

        assertThat(repo.moveItem(copy, 0, 3, 5)).isTrue()

        assertThat(dao.getAt(HOME, 0, 3, 5)!!.instance).isEqualTo(1)
        assertThat(dao.getAt(HOME, 0, 0, 0)!!.instance).isEqualTo(0)
    }

    @Test
    fun removingACopyKeepsTheOriginalAndRemovingTheAppFirstTakesTheLowestCopyWhenTheOriginalIsGone() = runTest {
        val a = app("a")
        repo.addToHome(a, 4, 6)
        val copy1 = repo.addCopyToHome(a, 4, 6)!!
        repo.addCopyToHome(a, 4, 6)

        repo.removeFromHome(copy1)
        assertThat(homeRows().map { it.instance }).containsExactly(0, 2)

        repo.removeFromHome(a)
        repo.removeFromHome(a) // the original is gone: the lowest copy goes
        assertThat(homeRows()).isEmpty()
    }

    @Test
    fun aCopyDoesNotBreakAFolderThatHoldsTheOriginal() = runTest {
        val a = app("a")
        val b = app("b")
        repo.addToHome(a, 4, 6)
        repo.addToHome(b, 4, 6)
        repo.createFolder(a, b, "F")

        val copy = repo.addCopyToHome(a, 4, 6)

        assertThat(copy!!.instance).isEqualTo(1)
        assertThat(homeRows().filter { it.isApp }.map { it.slotKey }).containsExactly(copy.slotKey)
    }
}
