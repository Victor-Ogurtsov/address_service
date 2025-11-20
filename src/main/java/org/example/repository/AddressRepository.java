package org.example.repository;

import java.util.List;
import java.util.Map;

public interface AddressRepository {

    Map<String, Integer> getHousesCountByCities();

    Map<String, Integer> getHousesCountByStreetsInCity(Integer id);

    boolean existsCityById(Integer id);

    Map<String, Integer> getHousesCountByFullAddressHouse(Integer cityId, Integer streetId);

    Integer searchHouseId(Integer streetIdList, String houseNumber);

    Integer searchCityId(List<String> addressSubstringList, String cityType);

    Integer searchStreetId(List<String> addressSubstringList, String streetType, Integer cityIdList);

    String getFullAddressByHouseId(Integer houseId);
}
