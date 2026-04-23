package com.cable.management.data.local;

import androidx.annotation.NonNull;
import androidx.room.EntityDeleteOrUpdateAdapter;
import androidx.room.EntityInsertAdapter;
import androidx.room.RoomDatabase;
import androidx.room.coroutines.FlowUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.SQLiteStatementUtil;
import androidx.sqlite.SQLiteStatement;
import java.lang.Class;
import java.lang.NullPointerException;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class PlanDao_Impl implements PlanDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<LocalPlan> __insertAdapterOfLocalPlan;

  private final EntityDeleteOrUpdateAdapter<LocalPlan> __updateAdapterOfLocalPlan;

  public PlanDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfLocalPlan = new EntityInsertAdapter<LocalPlan>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `plans` (`id`,`name`,`amount`,`createdAt`,`synced`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          @NonNull final LocalPlan entity) {
        if (entity.getId() == null) {
          statement.bindNull(1);
        } else {
          statement.bindText(1, entity.getId());
        }
        if (entity.getName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.getName());
        }
        statement.bindDouble(3, entity.getAmount());
        statement.bindLong(4, entity.getCreatedAt());
        final int _tmp = entity.getSynced() ? 1 : 0;
        statement.bindLong(5, _tmp);
      }
    };
    this.__updateAdapterOfLocalPlan = new EntityDeleteOrUpdateAdapter<LocalPlan>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `plans` SET `id` = ?,`name` = ?,`amount` = ?,`createdAt` = ?,`synced` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement,
          @NonNull final LocalPlan entity) {
        if (entity.getId() == null) {
          statement.bindNull(1);
        } else {
          statement.bindText(1, entity.getId());
        }
        if (entity.getName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.getName());
        }
        statement.bindDouble(3, entity.getAmount());
        statement.bindLong(4, entity.getCreatedAt());
        final int _tmp = entity.getSynced() ? 1 : 0;
        statement.bindLong(5, _tmp);
        if (entity.getId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, entity.getId());
        }
      }
    };
  }

  @Override
  public Object insert(final LocalPlan plan, final Continuation<? super Unit> $completion) {
    if (plan == null) throw new NullPointerException();
    return DBUtil.performSuspending(__db, false, true, (_connection) -> {
      __insertAdapterOfLocalPlan.insert(_connection, plan);
      return Unit.INSTANCE;
    }, $completion);
  }

  @Override
  public Object update(final LocalPlan plan, final Continuation<? super Unit> $completion) {
    if (plan == null) throw new NullPointerException();
    return DBUtil.performSuspending(__db, false, true, (_connection) -> {
      __updateAdapterOfLocalPlan.handle(_connection, plan);
      return Unit.INSTANCE;
    }, $completion);
  }

  @Override
  public Flow<List<LocalPlan>> getAll() {
    final String _sql = "SELECT * FROM plans ORDER BY name";
    return FlowUtil.createFlow(__db, false, new String[] {"plans"}, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfName = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "name");
        final int _columnIndexOfAmount = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "amount");
        final int _columnIndexOfCreatedAt = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "createdAt");
        final int _columnIndexOfSynced = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "synced");
        final List<LocalPlan> _result = new ArrayList<LocalPlan>();
        while (_stmt.step()) {
          final LocalPlan _item;
          final String _tmpId;
          if (_stmt.isNull(_columnIndexOfId)) {
            _tmpId = null;
          } else {
            _tmpId = _stmt.getText(_columnIndexOfId);
          }
          final String _tmpName;
          if (_stmt.isNull(_columnIndexOfName)) {
            _tmpName = null;
          } else {
            _tmpName = _stmt.getText(_columnIndexOfName);
          }
          final double _tmpAmount;
          _tmpAmount = _stmt.getDouble(_columnIndexOfAmount);
          final long _tmpCreatedAt;
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt);
          final boolean _tmpSynced;
          final int _tmp;
          _tmp = (int) (_stmt.getLong(_columnIndexOfSynced));
          _tmpSynced = _tmp != 0;
          _item = new LocalPlan(_tmpId,_tmpName,_tmpAmount,_tmpCreatedAt,_tmpSynced);
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public Object getUnsynced(final Continuation<? super List<LocalPlan>> $completion) {
    final String _sql = "SELECT * FROM plans WHERE synced = 0";
    return DBUtil.performSuspending(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfName = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "name");
        final int _columnIndexOfAmount = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "amount");
        final int _columnIndexOfCreatedAt = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "createdAt");
        final int _columnIndexOfSynced = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "synced");
        final List<LocalPlan> _result = new ArrayList<LocalPlan>();
        while (_stmt.step()) {
          final LocalPlan _item;
          final String _tmpId;
          if (_stmt.isNull(_columnIndexOfId)) {
            _tmpId = null;
          } else {
            _tmpId = _stmt.getText(_columnIndexOfId);
          }
          final String _tmpName;
          if (_stmt.isNull(_columnIndexOfName)) {
            _tmpName = null;
          } else {
            _tmpName = _stmt.getText(_columnIndexOfName);
          }
          final double _tmpAmount;
          _tmpAmount = _stmt.getDouble(_columnIndexOfAmount);
          final long _tmpCreatedAt;
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt);
          final boolean _tmpSynced;
          final int _tmp;
          _tmp = (int) (_stmt.getLong(_columnIndexOfSynced));
          _tmpSynced = _tmp != 0;
          _item = new LocalPlan(_tmpId,_tmpName,_tmpAmount,_tmpCreatedAt,_tmpSynced);
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    }, $completion);
  }

  @Override
  public Object delete(final String id, final Continuation<? super Unit> $completion) {
    final String _sql = "DELETE FROM plans WHERE id = ?";
    return DBUtil.performSuspending(__db, false, true, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        if (id == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, id);
        }
        _stmt.step();
        return Unit.INSTANCE;
      } finally {
        _stmt.close();
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
