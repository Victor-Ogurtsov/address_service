package org.example.repository.extractor;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@Component
public class CountByGoalListExtractor implements ResultSetExtractor<Map<String, Integer>> {
    @Override
    public Map<String, Integer> extractData(ResultSet rs) throws SQLException, DataAccessException {
        Map<String, Integer> stringIntegerMap = new HashMap<>();
        while (rs.next()) {
            String goal = rs.getString("goal");
            Integer count = rs.getInt("count");
            if (goal != null && count > 0) {
                stringIntegerMap.put(goal, count);
            }
        }
        return stringIntegerMap;
    }
}
