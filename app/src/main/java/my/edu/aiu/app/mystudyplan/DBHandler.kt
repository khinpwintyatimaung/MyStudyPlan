package my.edu.aiu.app.mystudyplan

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// simple model class representing one row / entry
// from the "mycourses" table. This is what the
// list view (LazyColumn) will render.
data class Course(
    val id: Int,
    val name: String,
    val duration: String,
    val description: String,
    val tracks: String
)

// creating a constructor
// for our database handler
class DBHandler
    (context: Context?) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {
    // below method is for creating a database
    // by running a sqlite query
    override fun onCreate(db: SQLiteDatabase) {
        // on below line we are creating
        // an sqlite query and we are
        // setting our column names
        // along with their data types.
        val query = ("CREATE TABLE " + TABLE_NAME + " ("
                + ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + NAME_COL + " TEXT,"
                + DURATION_COL + " TEXT,"
                + DESCRIPTION_COL + " TEXT,"
                + TRACKS_COL + " TEXT)")

        // at last we are calling a exec sql
        // method to execute above sql query
        db.execSQL(query)
    }

    // this method is use to add new
    // course to our sqlite database.
    fun addNewCourse(
        courseName: String?,
        courseDuration: String?,
        courseDescription: String?,
        courseTracks: String?
    ) {

        // on below line we are creating a variable for
        // our sqlite database and calling writable method
        // as we are writing data in our database.
        val db = this.writableDatabase

        // on below line we are creating a
        // variable for content values.
        val values = ContentValues()

        // on below line we are passing all values
        // along with its key and value pair.
        values.put(NAME_COL, courseName)
        values.put(DURATION_COL, courseDuration)
        values.put(DESCRIPTION_COL, courseDescription)
        values.put(TRACKS_COL, courseTracks)

        // after adding all values we are passing
        // content values to our table.
        db.insert(TABLE_NAME, null, values)

        // at last we are closing our
        // database after adding database.
        db.close()
    }

    // ---------- NEW: read all rows back out for the list view ----------
    // this method queries every row in the table and maps each
    // cursor row into a Course object, returning the full list.
    fun getAllCourses(): List<Course> {
        val courseList = mutableListOf<Course>()

        // readableDatabase is enough since we are only querying
        val db = this.readableDatabase

        // "SELECT * FROM mycourses ORDER BY id DESC" -> newest first
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_NAME ORDER BY $ID_COL DESC",
            null
        )

        // moveToNext() returns false once there are no more rows
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(ID_COL))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(NAME_COL))
                val duration = cursor.getString(cursor.getColumnIndexOrThrow(DURATION_COL))
                val description = cursor.getString(cursor.getColumnIndexOrThrow(DESCRIPTION_COL))
                val tracks = cursor.getString(cursor.getColumnIndexOrThrow(TRACKS_COL))

                courseList.add(Course(id, name, duration, description, tracks))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return courseList
    }

    // ---------- NEW: delete a single row, handy for the list view ----------
    fun deleteCourse(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_NAME, "$ID_COL = ?", arrayOf(id.toString()))
        db.close()
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    companion object {
        private const val DB_NAME = "coursedb"
        private const val DB_VERSION = 1
        private const val TABLE_NAME = "mycourses"
        private const val ID_COL = "id"
        private const val NAME_COL = "name"
        private const val DURATION_COL = "duration"
        private const val DESCRIPTION_COL = "description"
        private const val TRACKS_COL = "tracks"
    }
}