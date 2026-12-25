package com.qianjh.ryzen.framework.common.util;

import com.qianjh.ryzen.framework.common.util.dto.TimePoint;
import com.qianjh.ryzen.framework.common.util.dto.TimePoints;
import com.qianjh.ryzen.framework.common.util.dto.TimePointsReport;

import java.util.ArrayList;
import java.util.List;

/**
 * 重复造轮子了，改为使用StopWatch
 */
@Deprecated
public final class PerformanceUtils {

    public static TimePointsReport report(TimePoints entity) {
        List<TimePoint> timePoints = entity.getPoints();

        List<TimePointsReport.Point> points = new ArrayList<>();

        // 整体耗时
        long usedTime = entity.getUpdateTime() - entity.getCreateTime();

        // 各自耗时
        Long lastPoint = null;
        for (TimePoint timePoint : timePoints) {
            if (lastPoint != null) {
                points.add(
                        TimePointsReport.Point.builder()
                                .label(timePoint.getLabel())
                                .usedTime(timePoint.getTimestamp() - lastPoint)
                                .build()
                );
            }
            lastPoint = timePoint.getTimestamp();
        }

        return TimePointsReport.builder()
                .usedTime(usedTime)
                .points(points)
                .build();
    }

}
