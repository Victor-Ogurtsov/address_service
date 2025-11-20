package org.example.service;

import org.example.dto.ResponseHouseByStringQueryDto;

import java.util.Map;

public interface AddressService {

    Map<String, Integer> getCitiesWithCountHouse();

    Map<String, Integer> getStreetsWithCountHousesByCityId(Integer cityId);

    Map<String, Integer> getHousesWithFullAddressAndApartmentsCount(Integer cityId, Integer streetId);

    ResponseHouseByStringQueryDto searchHouse(String request);

}
