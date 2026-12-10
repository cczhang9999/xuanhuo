package com.yabo.util;

import org.activiti.engine.RuntimeService;
import org.activiti.engine.impl.RuntimeServiceImpl;
import org.activiti.engine.impl.db.DbSqlSession;
import org.activiti.engine.impl.interceptor.Command;
import org.activiti.engine.impl.interceptor.CommandContext;
import org.activiti.engine.impl.interceptor.CommandExecutor;
import org.activiti.engine.impl.persistence.entity.TimerEntity;
import org.activiti.engine.runtime.Job;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
@Component
public class JobUtil {
    @Autowired
    private RuntimeService runtimeService;

    public void executeUpdate(TimerEntity timerEntity){
        RuntimeServiceImpl rsi = (RuntimeServiceImpl) runtimeService;
        CommandExecutor commandExecutor = rsi.getCommandExecutor();
        commandExecutor.execute(new UpdateTimerCommand(timerEntity));
    }

    public void modifyDueDate(Job job, Date dueDate){
        if(job !=null) {
            if (job instanceof TimerEntity){
                TimerEntity timer = (TimerEntity) job;
                timer.setDuedate(dueDate);
                executeUpdate(timer);
            }
        }
    }

    private final class UpdateTimerCommand implements Command<TimerEntity> {
        private final TimerEntity timerEntity;
        public UpdateTimerCommand(TimerEntity timerEntity){
            this.timerEntity = timerEntity;
        }

        @Autowired
        public TimerEntity execute(CommandContext commandContext){
            DbSqlSession dbSqlSession = commandContext.getDbSqlSession();
            String statement = dbSqlSession.getDbSqlSessionFactory()
                    .getUpdateStatement(timerEntity);
            dbSqlSession.getSqlSession().update(statement,timerEntity);
            return timerEntity;
        }

    }
}
