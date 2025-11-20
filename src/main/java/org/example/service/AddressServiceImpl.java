package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.ResponseHouseByStringQueryDto;
import org.example.exception.IncorrectRequestException;
import org.example.exception.NotFoundException;
import org.example.repository.AddressRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;

    @Override
    public Map<String, Integer> getCitiesWithCountHouse() {
        return addressRepository.getHousesCountByCities();
    }

    @Override
    public Map<String, Integer> getStreetsWithCountHousesByCityId(Integer cityId) {
        checkCityId(cityId);
        return addressRepository.getHousesCountByStreetsInCity(cityId);
    }

    @Override
    public Map<String, Integer> getHousesWithFullAddressAndApartmentsCount(Integer cityId, Integer streetId) {
        checkCityId(cityId);
        checkStreetId(streetId);
        return addressRepository.getHousesCountByFullAddressHouse(cityId, streetId);
    }

    @Override
    public ResponseHouseByStringQueryDto searchHouse(String request) {
        List<String> substringList  = new ArrayList<>(Stream.of(request.toLowerCase().replace(",", " ").split(" "))
                .filter(string -> !string.isEmpty()).toList());

        Map<String, List<String>> typeVariantsListByCityTypeFromBd = Map.of(
                "г.", List.of("город", "г", "г.", "гор"),
                "пгт.", List.of("посёлок городского типа", "пгт.", "пгт"),
                "рп.", List.of("рабочий посёлок", "рп.", "рп"),
                "гп.", List.of("городской посёлок", "гп.", "гп"),
                "нп.", List.of("населённый пункт", "нп.", "нп"),
                "дп.", List.of("дачный посёлок", "дп.", "дп"),
                "сп.", List.of("сельский посёлок", "сп.", "сп"));

        String cityType = substringList.stream()
                .filter(string -> !typeVariantsListByCityTypeFromBd.entrySet().stream()
                        .filter(entry -> entry.getValue().contains(string))
                        .toList().isEmpty()
                )
                .findFirst()
                .orElse(null);;

        substringList.remove(cityType);

        String cityTypeFromBd = null;
        if (cityType != null) {
            substringList.remove(cityType);

            System.out.println(substringList);
            cityTypeFromBd = typeVariantsListByCityTypeFromBd.entrySet().stream()
                    .filter(entry -> entry.getValue().contains(cityType))
                    .map(Map.Entry::getKey).findFirst().orElse(null);

        }

        Integer cityId = addressRepository.searchCityId(substringList, cityTypeFromBd);

        if (cityId == null) {
            throw new NotFoundException("По введенному запросу адрес не найден");
        } else {
            Map<String, List<String>> typeVariantsListByStreetTypeFromBd = Map.of("г.", List.of("город", "г", "г.", "гор"),
                    "б-р", List.of("бульвар", "б-р"),
                    "пер-д", List.of("переезд", "пер-д"),
                    "пер.", List.of("переулок", "пер."),
                    "пл.", List.of("площадь", "пл."),
                    "пр-к", List.of("проспект", "пр-к"),
                    "ул.", List.of("улица", "ул."),
                    "ш.", List.of("шоссе — сп", "ш."));

            String streetType = substringList.stream()
                    .filter(string -> !typeVariantsListByStreetTypeFromBd.entrySet().stream()
                            .filter(entry -> entry.getValue().contains(string))
                            .toList().isEmpty()
                    )
                    .findFirst()
                    .orElse(null);

            substringList.remove(streetType);

            String streetTypeFromBd = null;
            if (streetType != null) {
                substringList.remove(streetType);

                System.out.println(substringList);
                streetTypeFromBd = typeVariantsListByStreetTypeFromBd.entrySet().stream()
                        .filter(entry -> entry.getValue().contains(streetType))
                        .map(Map.Entry::getKey).findFirst().orElse(null);

            }

            Integer streetId = addressRepository.searchStreetId(substringList, streetTypeFromBd, cityId);

            if (streetId == null) {
                throw new NotFoundException("По введенному запросу адрес не найден");
            } else {

                String stringNumberHouseStart = substringList.stream()
                        .filter(string -> List.of("дом", "д", "д.").contains(string))
                        .findFirst().orElse(null);

                String numberHouse = null;
                if (stringNumberHouseStart != null) {
                    int index = substringList.indexOf(stringNumberHouseStart);
                    if (index + 1 < substringList.size()) {
                        numberHouse = substringList.get(index + 1);
                    }
                } else {
                    if (substringList.get(substringList.size() - 1).matches("-?\\d+")
                            && !substringList.get(substringList.size() - 2).matches("-?\\d+")) {
                        numberHouse = substringList.get(substringList.size() - 1);
                    }
                }

                Map<String, List<String>> typeVariantsListByHouseTypeFromBd = Map.of("стр.", List.of("строение", "стр.", "стр"),
                        "помещ.", List.of("помещение", "помещ.", "помещ"),
                        "зд.", List.of("здание", "зд.", "зд"),
                        "корп.", List.of("корпус", "корп.", "корп"));

                String houseType = substringList.stream()
                        .filter(string -> !typeVariantsListByHouseTypeFromBd.entrySet().stream()
                                .filter(entry -> entry.getValue().contains(string))
                                .toList().isEmpty()
                        )
                        .findFirst()
                        .orElse(null);;

                String additionalHouseNumber = null;
                String houseTypeFromBd = null;
                if (houseType != null) {
                    System.out.println(substringList);
                    houseTypeFromBd = typeVariantsListByHouseTypeFromBd.entrySet().stream()
                            .filter(entry -> entry.getValue().contains(houseType))
                            .map(entry -> entry.getKey()).findFirst().orElse(null);


                    int index = substringList.indexOf(houseType);

                    if (index + 1 < substringList.size()) {
                        additionalHouseNumber = substringList.get(index + 1);
                    }

                }

                String fullNumberHouse = numberHouse;

                if (houseType != null && additionalHouseNumber != null) {
                    fullNumberHouse += " " + houseTypeFromBd + " " + additionalHouseNumber;
                }


                Integer houseId = addressRepository.searchHouseId(streetId, fullNumberHouse);

                String fullAddress = addressRepository.getFullAddressByHouseId(houseId);

                return new ResponseHouseByStringQueryDto(houseId, fullAddress);
            }
        }
    }

    private void checkCityId(Integer cityId) {
        if (cityId != null) {
            if (cityId <= 0) {
                log.info("Ошибка. Идентификатор города меньше нуля, cityId = {}", cityId);
                throw new IncorrectRequestException("Идентификатор города должен быть больше нуля!");
            }
            if (!addressRepository.existsCityById(cityId)) {
                log.info("Ошибка. Запись о городе с cityId = {} не найдена", cityId);
                throw new NotFoundException("Город с id = " + cityId + " не найден!");
            }
        }
    }

    private void checkStreetId(Integer streetId) {
        if (streetId != null) {
            if (streetId <= 0) {
                log.info("Ошибка. Идентификатор улицы меньше нуля, streetId = {}", streetId);
                throw new IncorrectRequestException("Идентификатор улицы должен быть больше нуля!");
            }
            if (!addressRepository.existsCityById(streetId)) {
                log.info("Ошибка. Запись об улице с streetId = {} не найдена", streetId);
                throw new NotFoundException("Улица с id = " + streetId + " не найдена!");
            }
        }
    }
}
