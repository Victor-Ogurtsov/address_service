package org.example.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.RequestSearchAddressDto;
import org.example.dto.ResponseHouseByStringQueryDto;
import org.example.service.AddressService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(path = "/v1")
@Slf4j
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping("/cities")
    Map<String, Integer> getCitiesWithCountHouse() {
        log.info("Запрос перечня городов с указанием количества домов");
        return addressService.getCitiesWithCountHouse();
    }

    @GetMapping("/streets")
    Map<String, Integer> getStreetsWithCountHousesByCityId(@RequestParam(name = "city_id", required = false) Integer cityId) {
        log.info("Запрос перечня улиц с указанием количества домов с отбором по городу, city_id = {}", cityId);
        return addressService.getStreetsWithCountHousesByCityId(cityId);
    }

    @GetMapping("/houses")
    Map<String, Integer> getHousesWithFullAddressAndApartmentsCount(@RequestParam(name = "city_id", required = false) Integer cityId,
                                                                    @RequestParam(name = "street_id", required = false) Integer streetId) {
        log.info("Запрос перечня домов с указанием полного адреса и количества квартир, city_id = {}, streetId = {}", cityId, streetId);
        return addressService.getHousesWithFullAddressAndApartmentsCount(cityId, streetId);
    }

    @GetMapping("/houses/search")
    ResponseHouseByStringQueryDto searchHouseByString(@RequestBody RequestSearchAddressDto searchAddressDto) {
        log.info("Запрос на поиск адреса дома по произвольной строке, request = \n{}", searchAddressDto.getRequest());
        return addressService.searchHouse(searchAddressDto.getRequest());
    }
}