package com.qianjh.ryzen.framework.common.dict;

/**
 * 通用任务执行状态
 * @author QianJH
 */
public enum CommonTaskState {
    /**
     * 待执行
     */
    PENDING,
    /**
     * 运行中
     */
    RUNNING,
    /**
     * 成功的
     */
    SUCCEEDED,
    /**
     * 失败的
     */
    FAILED,
    /**
     * 取消的
     */
    CANCELLED
}
