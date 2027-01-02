package com.pushuptracker.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.pushuptracker.data.local.dao.PushUpEntryDao;
import com.pushuptracker.data.local.dao.PushUpEntryDao_Impl;
import com.pushuptracker.data.local.dao.PushUpTypeDao;
import com.pushuptracker.data.local.dao.PushUpTypeDao_Impl;
import com.pushuptracker.data.local.dao.WorkoutSessionDao;
import com.pushuptracker.data.local.dao.WorkoutSessionDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile PushUpTypeDao _pushUpTypeDao;

  private volatile PushUpEntryDao _pushUpEntryDao;

  private volatile WorkoutSessionDao _workoutSessionDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(2) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `push_up_types` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL COLLATE NOCASE, `is_default` INTEGER NOT NULL, `is_hidden` INTEGER NOT NULL, `sort_order` INTEGER NOT NULL, `created_at_millis` INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_push_up_types_name` ON `push_up_types` (`name`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `push_up_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `type_id` INTEGER NOT NULL, `reps` INTEGER NOT NULL, `local_date` TEXT NOT NULL, `timestamp_millis` INTEGER NOT NULL, FOREIGN KEY(`type_id`) REFERENCES `push_up_types`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_push_up_entries_type_id` ON `push_up_entries` (`type_id`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_push_up_entries_local_date` ON `push_up_entries` (`local_date`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `workout_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `duration_seconds` INTEGER NOT NULL, `local_date` TEXT NOT NULL, `started_at_millis` INTEGER NOT NULL, `ended_at_millis` INTEGER NOT NULL, `note` TEXT NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sessions_local_date` ON `workout_sessions` (`local_date`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'c97b1ccc86ed6a03c3bb9e85b190a49e')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `push_up_types`");
        db.execSQL("DROP TABLE IF EXISTS `push_up_entries`");
        db.execSQL("DROP TABLE IF EXISTS `workout_sessions`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsPushUpTypes = new HashMap<String, TableInfo.Column>(6);
        _columnsPushUpTypes.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPushUpTypes.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPushUpTypes.put("is_default", new TableInfo.Column("is_default", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPushUpTypes.put("is_hidden", new TableInfo.Column("is_hidden", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPushUpTypes.put("sort_order", new TableInfo.Column("sort_order", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPushUpTypes.put("created_at_millis", new TableInfo.Column("created_at_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPushUpTypes = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPushUpTypes = new HashSet<TableInfo.Index>(1);
        _indicesPushUpTypes.add(new TableInfo.Index("index_push_up_types_name", true, Arrays.asList("name"), Arrays.asList("ASC")));
        final TableInfo _infoPushUpTypes = new TableInfo("push_up_types", _columnsPushUpTypes, _foreignKeysPushUpTypes, _indicesPushUpTypes);
        final TableInfo _existingPushUpTypes = TableInfo.read(db, "push_up_types");
        if (!_infoPushUpTypes.equals(_existingPushUpTypes)) {
          return new RoomOpenHelper.ValidationResult(false, "push_up_types(com.pushuptracker.data.local.entity.PushUpTypeEntity).\n"
                  + " Expected:\n" + _infoPushUpTypes + "\n"
                  + " Found:\n" + _existingPushUpTypes);
        }
        final HashMap<String, TableInfo.Column> _columnsPushUpEntries = new HashMap<String, TableInfo.Column>(5);
        _columnsPushUpEntries.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPushUpEntries.put("type_id", new TableInfo.Column("type_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPushUpEntries.put("reps", new TableInfo.Column("reps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPushUpEntries.put("local_date", new TableInfo.Column("local_date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPushUpEntries.put("timestamp_millis", new TableInfo.Column("timestamp_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPushUpEntries = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysPushUpEntries.add(new TableInfo.ForeignKey("push_up_types", "RESTRICT", "NO ACTION", Arrays.asList("type_id"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesPushUpEntries = new HashSet<TableInfo.Index>(2);
        _indicesPushUpEntries.add(new TableInfo.Index("index_push_up_entries_type_id", false, Arrays.asList("type_id"), Arrays.asList("ASC")));
        _indicesPushUpEntries.add(new TableInfo.Index("index_push_up_entries_local_date", false, Arrays.asList("local_date"), Arrays.asList("ASC")));
        final TableInfo _infoPushUpEntries = new TableInfo("push_up_entries", _columnsPushUpEntries, _foreignKeysPushUpEntries, _indicesPushUpEntries);
        final TableInfo _existingPushUpEntries = TableInfo.read(db, "push_up_entries");
        if (!_infoPushUpEntries.equals(_existingPushUpEntries)) {
          return new RoomOpenHelper.ValidationResult(false, "push_up_entries(com.pushuptracker.data.local.entity.PushUpEntryEntity).\n"
                  + " Expected:\n" + _infoPushUpEntries + "\n"
                  + " Found:\n" + _existingPushUpEntries);
        }
        final HashMap<String, TableInfo.Column> _columnsWorkoutSessions = new HashMap<String, TableInfo.Column>(6);
        _columnsWorkoutSessions.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWorkoutSessions.put("duration_seconds", new TableInfo.Column("duration_seconds", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWorkoutSessions.put("local_date", new TableInfo.Column("local_date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWorkoutSessions.put("started_at_millis", new TableInfo.Column("started_at_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWorkoutSessions.put("ended_at_millis", new TableInfo.Column("ended_at_millis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWorkoutSessions.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysWorkoutSessions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesWorkoutSessions = new HashSet<TableInfo.Index>(1);
        _indicesWorkoutSessions.add(new TableInfo.Index("index_workout_sessions_local_date", false, Arrays.asList("local_date"), Arrays.asList("ASC")));
        final TableInfo _infoWorkoutSessions = new TableInfo("workout_sessions", _columnsWorkoutSessions, _foreignKeysWorkoutSessions, _indicesWorkoutSessions);
        final TableInfo _existingWorkoutSessions = TableInfo.read(db, "workout_sessions");
        if (!_infoWorkoutSessions.equals(_existingWorkoutSessions)) {
          return new RoomOpenHelper.ValidationResult(false, "workout_sessions(com.pushuptracker.data.local.entity.WorkoutSessionEntity).\n"
                  + " Expected:\n" + _infoWorkoutSessions + "\n"
                  + " Found:\n" + _existingWorkoutSessions);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "c97b1ccc86ed6a03c3bb9e85b190a49e", "567dd255c240bcf5352887404604887d");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "push_up_types","push_up_entries","workout_sessions");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `push_up_entries`");
      _db.execSQL("DELETE FROM `push_up_types`");
      _db.execSQL("DELETE FROM `workout_sessions`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(PushUpTypeDao.class, PushUpTypeDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PushUpEntryDao.class, PushUpEntryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(WorkoutSessionDao.class, WorkoutSessionDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public PushUpTypeDao pushUpTypeDao() {
    if (_pushUpTypeDao != null) {
      return _pushUpTypeDao;
    } else {
      synchronized(this) {
        if(_pushUpTypeDao == null) {
          _pushUpTypeDao = new PushUpTypeDao_Impl(this);
        }
        return _pushUpTypeDao;
      }
    }
  }

  @Override
  public PushUpEntryDao pushUpEntryDao() {
    if (_pushUpEntryDao != null) {
      return _pushUpEntryDao;
    } else {
      synchronized(this) {
        if(_pushUpEntryDao == null) {
          _pushUpEntryDao = new PushUpEntryDao_Impl(this);
        }
        return _pushUpEntryDao;
      }
    }
  }

  @Override
  public WorkoutSessionDao workoutSessionDao() {
    if (_workoutSessionDao != null) {
      return _workoutSessionDao;
    } else {
      synchronized(this) {
        if(_workoutSessionDao == null) {
          _workoutSessionDao = new WorkoutSessionDao_Impl(this);
        }
        return _workoutSessionDao;
      }
    }
  }
}
