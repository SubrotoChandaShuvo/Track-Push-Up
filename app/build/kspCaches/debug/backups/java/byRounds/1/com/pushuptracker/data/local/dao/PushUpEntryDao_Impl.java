package com.pushuptracker.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.pushuptracker.data.local.entity.PushUpEntryEntity;
import com.pushuptracker.data.local.model.DayTotal;
import com.pushuptracker.data.local.model.EntryWithType;
import com.pushuptracker.data.local.model.TypeTotal;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PushUpEntryDao_Impl implements PushUpEntryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PushUpEntryEntity> __insertionAdapterOfPushUpEntryEntity;

  private final EntityInsertionAdapter<PushUpEntryEntity> __insertionAdapterOfPushUpEntryEntity_1;

  private final EntityDeletionOrUpdateAdapter<PushUpEntryEntity> __deletionAdapterOfPushUpEntryEntity;

  private final EntityDeletionOrUpdateAdapter<PushUpEntryEntity> __updateAdapterOfPushUpEntryEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public PushUpEntryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPushUpEntryEntity = new EntityInsertionAdapter<PushUpEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `push_up_entries` (`id`,`type_id`,`reps`,`local_date`,`timestamp_millis`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PushUpEntryEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTypeId());
        statement.bindLong(3, entity.getReps());
        statement.bindString(4, entity.getLocalDate());
        statement.bindLong(5, entity.getTimestampMillis());
      }
    };
    this.__insertionAdapterOfPushUpEntryEntity_1 = new EntityInsertionAdapter<PushUpEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `push_up_entries` (`id`,`type_id`,`reps`,`local_date`,`timestamp_millis`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PushUpEntryEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTypeId());
        statement.bindLong(3, entity.getReps());
        statement.bindString(4, entity.getLocalDate());
        statement.bindLong(5, entity.getTimestampMillis());
      }
    };
    this.__deletionAdapterOfPushUpEntryEntity = new EntityDeletionOrUpdateAdapter<PushUpEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `push_up_entries` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PushUpEntryEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfPushUpEntryEntity = new EntityDeletionOrUpdateAdapter<PushUpEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `push_up_entries` SET `id` = ?,`type_id` = ?,`reps` = ?,`local_date` = ?,`timestamp_millis` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PushUpEntryEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTypeId());
        statement.bindLong(3, entity.getReps());
        statement.bindString(4, entity.getLocalDate());
        statement.bindLong(5, entity.getTimestampMillis());
        statement.bindLong(6, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM push_up_entries WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM push_up_entries";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final PushUpEntryEntity entry,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPushUpEntryEntity.insertAndReturnId(entry);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<PushUpEntryEntity> entries,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPushUpEntryEntity_1.insert(entries);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final PushUpEntryEntity entry,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPushUpEntryEntity.handle(entry);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final PushUpEntryEntity entry,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfPushUpEntryEntity.handle(entry);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> observeDayTotal(final String localDate) {
    final String _sql = "SELECT COALESCE(SUM(reps), 0) FROM push_up_entries WHERE local_date = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, localDate);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"push_up_entries"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<TypeTotal>> observeTypeTotalsForDay(final String localDate) {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            t.id AS type_id,\n"
            + "            t.name AS type_name,\n"
            + "            t.is_hidden AS is_hidden,\n"
            + "            SUM(e.reps) AS total_reps,\n"
            + "            COUNT(e.id) AS entry_count\n"
            + "        FROM push_up_entries e\n"
            + "        INNER JOIN push_up_types t ON e.type_id = t.id\n"
            + "        WHERE e.local_date = ?\n"
            + "        GROUP BY t.id, t.name, t.is_hidden\n"
            + "        ORDER BY total_reps DESC, t.name COLLATE NOCASE ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, localDate);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"push_up_entries",
        "push_up_types"}, new Callable<List<TypeTotal>>() {
      @Override
      @NonNull
      public List<TypeTotal> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTypeId = 0;
          final int _cursorIndexOfTypeName = 1;
          final int _cursorIndexOfIsHidden = 2;
          final int _cursorIndexOfTotalReps = 3;
          final int _cursorIndexOfEntryCount = 4;
          final List<TypeTotal> _result = new ArrayList<TypeTotal>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TypeTotal _item;
            final long _tmpTypeId;
            _tmpTypeId = _cursor.getLong(_cursorIndexOfTypeId);
            final String _tmpTypeName;
            _tmpTypeName = _cursor.getString(_cursorIndexOfTypeName);
            final boolean _tmpIsHidden;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsHidden);
            _tmpIsHidden = _tmp != 0;
            final int _tmpTotalReps;
            _tmpTotalReps = _cursor.getInt(_cursorIndexOfTotalReps);
            final int _tmpEntryCount;
            _tmpEntryCount = _cursor.getInt(_cursorIndexOfEntryCount);
            _item = new TypeTotal(_tmpTypeId,_tmpTypeName,_tmpIsHidden,_tmpTotalReps,_tmpEntryCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<EntryWithType>> observeEntriesForDay(final String localDate) {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            e.id,\n"
            + "            e.type_id,\n"
            + "            t.name AS type_name,\n"
            + "            t.is_hidden AS is_type_hidden,\n"
            + "            e.reps,\n"
            + "            e.local_date,\n"
            + "            e.timestamp_millis\n"
            + "        FROM push_up_entries e\n"
            + "        INNER JOIN push_up_types t ON e.type_id = t.id\n"
            + "        WHERE e.local_date = ?\n"
            + "        ORDER BY e.timestamp_millis DESC, e.id DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, localDate);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"push_up_entries",
        "push_up_types"}, new Callable<List<EntryWithType>>() {
      @Override
      @NonNull
      public List<EntryWithType> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = 0;
          final int _cursorIndexOfTypeId = 1;
          final int _cursorIndexOfTypeName = 2;
          final int _cursorIndexOfIsTypeHidden = 3;
          final int _cursorIndexOfReps = 4;
          final int _cursorIndexOfLocalDate = 5;
          final int _cursorIndexOfTimestampMillis = 6;
          final List<EntryWithType> _result = new ArrayList<EntryWithType>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final EntryWithType _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTypeId;
            _tmpTypeId = _cursor.getLong(_cursorIndexOfTypeId);
            final String _tmpTypeName;
            _tmpTypeName = _cursor.getString(_cursorIndexOfTypeName);
            final boolean _tmpIsTypeHidden;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsTypeHidden);
            _tmpIsTypeHidden = _tmp != 0;
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final String _tmpLocalDate;
            _tmpLocalDate = _cursor.getString(_cursorIndexOfLocalDate);
            final long _tmpTimestampMillis;
            _tmpTimestampMillis = _cursor.getLong(_cursorIndexOfTimestampMillis);
            _item = new EntryWithType(_tmpId,_tmpTypeId,_tmpTypeName,_tmpIsTypeHidden,_tmpReps,_tmpLocalDate,_tmpTimestampMillis);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<DayTotal>> observeDayTotals() {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            local_date,\n"
            + "            SUM(reps) AS total_reps,\n"
            + "            COUNT(id) AS entry_count\n"
            + "        FROM push_up_entries\n"
            + "        GROUP BY local_date\n"
            + "        ORDER BY local_date DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"push_up_entries"}, new Callable<List<DayTotal>>() {
      @Override
      @NonNull
      public List<DayTotal> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalDate = 0;
          final int _cursorIndexOfTotalReps = 1;
          final int _cursorIndexOfEntryCount = 2;
          final List<DayTotal> _result = new ArrayList<DayTotal>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayTotal _item;
            final String _tmpLocalDate;
            _tmpLocalDate = _cursor.getString(_cursorIndexOfLocalDate);
            final int _tmpTotalReps;
            _tmpTotalReps = _cursor.getInt(_cursorIndexOfTotalReps);
            final int _tmpEntryCount;
            _tmpEntryCount = _cursor.getInt(_cursorIndexOfEntryCount);
            _item = new DayTotal(_tmpLocalDate,_tmpTotalReps,_tmpEntryCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<DayTotal>> observeDayTotalsForType(final long typeId) {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            local_date,\n"
            + "            SUM(reps) AS total_reps,\n"
            + "            COUNT(id) AS entry_count\n"
            + "        FROM push_up_entries\n"
            + "        WHERE type_id = ?\n"
            + "        GROUP BY local_date\n"
            + "        ORDER BY local_date DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, typeId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"push_up_entries"}, new Callable<List<DayTotal>>() {
      @Override
      @NonNull
      public List<DayTotal> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalDate = 0;
          final int _cursorIndexOfTotalReps = 1;
          final int _cursorIndexOfEntryCount = 2;
          final List<DayTotal> _result = new ArrayList<DayTotal>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayTotal _item;
            final String _tmpLocalDate;
            _tmpLocalDate = _cursor.getString(_cursorIndexOfLocalDate);
            final int _tmpTotalReps;
            _tmpTotalReps = _cursor.getInt(_cursorIndexOfTotalReps);
            final int _tmpEntryCount;
            _tmpEntryCount = _cursor.getInt(_cursorIndexOfEntryCount);
            _item = new DayTotal(_tmpLocalDate,_tmpTotalReps,_tmpEntryCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Integer> observeAllTimeTotal() {
    final String _sql = "SELECT COALESCE(SUM(reps), 0) FROM push_up_entries";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"push_up_entries"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<TypeTotal>> observeAllTimeTypeTotals() {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            t.id AS type_id,\n"
            + "            t.name AS type_name,\n"
            + "            t.is_hidden AS is_hidden,\n"
            + "            SUM(e.reps) AS total_reps,\n"
            + "            COUNT(e.id) AS entry_count\n"
            + "        FROM push_up_entries e\n"
            + "        INNER JOIN push_up_types t ON e.type_id = t.id\n"
            + "        GROUP BY t.id, t.name, t.is_hidden\n"
            + "        ORDER BY total_reps DESC, t.name COLLATE NOCASE ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"push_up_entries",
        "push_up_types"}, new Callable<List<TypeTotal>>() {
      @Override
      @NonNull
      public List<TypeTotal> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTypeId = 0;
          final int _cursorIndexOfTypeName = 1;
          final int _cursorIndexOfIsHidden = 2;
          final int _cursorIndexOfTotalReps = 3;
          final int _cursorIndexOfEntryCount = 4;
          final List<TypeTotal> _result = new ArrayList<TypeTotal>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TypeTotal _item;
            final long _tmpTypeId;
            _tmpTypeId = _cursor.getLong(_cursorIndexOfTypeId);
            final String _tmpTypeName;
            _tmpTypeName = _cursor.getString(_cursorIndexOfTypeName);
            final boolean _tmpIsHidden;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsHidden);
            _tmpIsHidden = _tmp != 0;
            final int _tmpTotalReps;
            _tmpTotalReps = _cursor.getInt(_cursorIndexOfTotalReps);
            final int _tmpEntryCount;
            _tmpEntryCount = _cursor.getInt(_cursorIndexOfEntryCount);
            _item = new TypeTotal(_tmpTypeId,_tmpTypeName,_tmpIsHidden,_tmpTotalReps,_tmpEntryCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllEntries(final Continuation<? super List<PushUpEntryEntity>> $completion) {
    final String _sql = "SELECT * FROM push_up_entries ORDER BY timestamp_millis ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PushUpEntryEntity>>() {
      @Override
      @NonNull
      public List<PushUpEntryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTypeId = CursorUtil.getColumnIndexOrThrow(_cursor, "type_id");
          final int _cursorIndexOfReps = CursorUtil.getColumnIndexOrThrow(_cursor, "reps");
          final int _cursorIndexOfLocalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "local_date");
          final int _cursorIndexOfTimestampMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp_millis");
          final List<PushUpEntryEntity> _result = new ArrayList<PushUpEntryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PushUpEntryEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTypeId;
            _tmpTypeId = _cursor.getLong(_cursorIndexOfTypeId);
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final String _tmpLocalDate;
            _tmpLocalDate = _cursor.getString(_cursorIndexOfLocalDate);
            final long _tmpTimestampMillis;
            _tmpTimestampMillis = _cursor.getLong(_cursorIndexOfTimestampMillis);
            _item = new PushUpEntryEntity(_tmpId,_tmpTypeId,_tmpReps,_tmpLocalDate,_tmpTimestampMillis);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getEntryById(final long id,
      final Continuation<? super PushUpEntryEntity> $completion) {
    final String _sql = "SELECT * FROM push_up_entries WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PushUpEntryEntity>() {
      @Override
      @Nullable
      public PushUpEntryEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTypeId = CursorUtil.getColumnIndexOrThrow(_cursor, "type_id");
          final int _cursorIndexOfReps = CursorUtil.getColumnIndexOrThrow(_cursor, "reps");
          final int _cursorIndexOfLocalDate = CursorUtil.getColumnIndexOrThrow(_cursor, "local_date");
          final int _cursorIndexOfTimestampMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp_millis");
          final PushUpEntryEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTypeId;
            _tmpTypeId = _cursor.getLong(_cursorIndexOfTypeId);
            final int _tmpReps;
            _tmpReps = _cursor.getInt(_cursorIndexOfReps);
            final String _tmpLocalDate;
            _tmpLocalDate = _cursor.getString(_cursorIndexOfLocalDate);
            final long _tmpTimestampMillis;
            _tmpTimestampMillis = _cursor.getLong(_cursorIndexOfTimestampMillis);
            _result = new PushUpEntryEntity(_tmpId,_tmpTypeId,_tmpReps,_tmpLocalDate,_tmpTimestampMillis);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
