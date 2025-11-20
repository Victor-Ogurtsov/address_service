package org.example.repository;

import lombok.RequiredArgsConstructor;
import org.example.repository.extractor.CountByGoalListExtractor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class AddressRepositoryImpl implements AddressRepository {

    private final JdbcTemplate jdbcTemplate;

    private final CountByGoalListExtractor countByGoalListExtractor;

    @Override
    public Map<String, Integer> getHousesCountByCities() {
        String sql = "select c.name goal, count(h.id) count from cities c " +
                "left join streets s on c.id = s.city_id " +
                "left join houses h on s.id = h.street_id  group by c.name;";

        return jdbcTemplate.query(sql, countByGoalListExtractor);
    }

    @Override
    public Map<String, Integer> getHousesCountByStreetsInCity(Integer cityId) {
        String sql = "select s.name goal, count(h.id) count from streets s " +
                "left join cities c on s.city_id = c.id " +
                "left join houses h on s.id = h.street_id  " +
                "where (?::integer IS NULL OR c.id = ?) " +
                "group by s.name;";

        return jdbcTemplate.query(sql, countByGoalListExtractor, cityId, cityId);
    }

    @Override
    public boolean existsCityById(Integer id) {
        String sql = "SELECT EXISTS(SELECT 1 FROM cities WHERE id = ?)";
        return Boolean.TRUE.equals(
                jdbcTemplate.queryForObject(sql, Boolean.class, id)
        );
    }

    @Override
    public Map<String, Integer> getHousesCountByFullAddressHouse(Integer cityId, Integer streetId) {
        String sql = "select c.name || ', ' || s.name || ', д. ' || h.number goal, count(h.id) count from streets s " +
                "left join cities c on s.city_id = c.id " +
                "left join houses h on s.id = h.street_id  " +
                "left join apartments a on h.id = a.house_id  " +
                "where (?::integer IS NULL OR c.id = ?) " +
                "and (?::integer IS NULL OR s.id = ?) " +
                "group by h.number, s.name, c.name;";

        return jdbcTemplate.query(sql, countByGoalListExtractor, cityId, cityId, streetId, streetId);
    }

    public Integer searchCityId(List<String> addressSubstringList, String cityType) {
        StringBuilder sql = new StringBuilder(
                "SELECT c.id FROM cities c " +
                        "WHERE (1=0 "
        );

        List<Object> params = new ArrayList<>();

        for (String substring : addressSubstringList) {
            String searchPattern = "%" + substring + "%";
            sql.append(" OR LOWER(c.name) LIKE ?");

            params.add(searchPattern);
        }

        sql.append(") AND (?::text IS NULL OR LOWER(c.name) LIKE ?);");
        params.add(cityType);
        params.add(cityType == null ? " " : "%" + cityType + "%");

        Integer cityId;
        try {
            cityId = jdbcTemplate.queryForObject(sql.toString(), Integer.class, params.toArray());
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
        return cityId;
    }

    public Integer searchStreetId(List<String> addressSubstringList, String streetType, Integer cityId) {
        StringBuilder sql = new StringBuilder(
                "SELECT s.id FROM streets s " +
                        "WHERE (1 = 0 "
        );

        List<Object> params = new ArrayList<>();

        for (String substring : addressSubstringList) {
            String searchPattern = "%" + substring + "%";
            sql.append(" OR LOWER(s.name) LIKE ?");

            params.add(searchPattern);
        }
        sql.append(") AND s.city_id = ? AND (?::text IS NULL OR LOWER(s.name) LIKE ?);");

        params.add(cityId);
        params.add(streetType);
        params.add(streetType == null ? " " : "%" + streetType + "%");

        Integer streetId;
        try {
            streetId = jdbcTemplate.queryForObject(sql.toString(), Integer.class, params.toArray());
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
        return streetId;
    }

    public Integer searchHouseId(Integer streetId, String houseNumber) {

        StringBuilder sql = new StringBuilder("SELECT h.id FROM houses h WHERE h.street_id = ? AND h.number = ?;");

        Integer houseId;
        try {
            houseId = jdbcTemplate.queryForObject(sql.toString(), Integer.class, streetId, houseNumber);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
        return houseId;
    }

    public String getFullAddressByHouseId(Integer houseId) {
        String sql = "select c.name || ', ' || s.name || ', д. ' || h.number goal from cities c " +
                "left join streets s on s.city_id = c.id " +
                "left join houses h on s.id = h.street_id  " +
                "where h.id = ?";

        String fullAddress;
        try {
            fullAddress = jdbcTemplate.queryForObject(sql, String.class, houseId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
        return fullAddress;
    }
}