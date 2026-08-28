package com.intellect.dbqueryexecutor.serviceimpl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.intellect.dbqueryexecutor.dto.QueryRequest;
import com.intellect.dbqueryexecutor.dto.QueryResponse;

@Service
public class DynamicQueryService {

    private final DynamicDataSourceManager dataSourceManager;

    public DynamicQueryService(DynamicDataSourceManager dataSourceManager) {
        this.dataSourceManager = dataSourceManager;
    }

    public QueryResponse execute(QueryRequest request) {

        JdbcTemplate jdbcTemplate =
                dataSourceManager.getJdbcTemplate(request.getDatabase());

        String sql = request.getSql().trim();

        Object[] paramArray = request.getParams() != null
                ? request.getParams().toArray()
                : new Object[0];

        if (isQuery(sql)) {

            List<Map<String, Object>> rows;

            if (paramArray.length == 0) {
                rows = jdbcTemplate.queryForList(sql);
            } else {
                rows = jdbcTemplate.queryForList(sql, paramArray);
            }

            List<String> columns = new ArrayList<String>();

            if (!rows.isEmpty()) {
                for (String column : rows.get(0).keySet()) {
                    columns.add(column);
                }
            }

            return new QueryResponse(
                    true,
                    rows,
                    -1,
                    columns,
                    "Query executed successfully"
            );

        } else {

            int updateCount;

            if (paramArray.length == 0) {
                updateCount = jdbcTemplate.update(sql);
            } else {
                updateCount = jdbcTemplate.update(sql, paramArray);
            }

            return new QueryResponse(
                    false,
                    Collections.<Map<String, Object>>emptyList(),
                    updateCount,
                    Collections.<String>emptyList(),
                    "Update executed successfully"
            );
        }
    }
    
    private boolean isQuery(String sql) {
        String lower = sql.toLowerCase(Locale.ROOT);
        return lower.startsWith("select")
            || lower.startsWith("show")
            || lower.startsWith("describe")
            || lower.startsWith("with")
            || lower.startsWith("explain");
    }
}
