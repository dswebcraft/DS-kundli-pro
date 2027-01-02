package com.example.data.cities

import com.example.data.model.CityLocation

object IndianCities {

    val stateDistrictMap: Map<String, List<CityLocation>> by lazy {
        buildMap {
            put("Uttar Pradesh", StateDistrictsData.uttarPradesh75)
            putAll(StateDistrictsData.otherStatesAndUts)
        }.toSortedMap()
    }

    val allStates: List<String> by lazy { stateDistrictMap.keys.toList() }

    val all: List<CityLocation> by lazy {
        stateDistrictMap.values.flatten()
    }

    fun districtsForState(state: String): List<CityLocation> =
        stateDistrictMap[state] ?: all

    fun districtsForStateSearch(state: String, query: String): List<CityLocation> {
        val list = districtsForState(state)
        val q = query.trim().lowercase()
        if (q.isEmpty()) return list
        return list.filter { it.name.lowercase().contains(q) }
    }

    fun search(query: String): List<CityLocation> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter {
            it.name.lowercase().contains(q) || it.state.lowercase().contains(q)
        }
    }
}
