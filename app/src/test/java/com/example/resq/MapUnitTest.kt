package com.example.resq

import com.example.resq.model.MapMarkerItem
import com.example.resq.model.MapStateModel
import com.example.resq.repository.MapRepository
import com.example.resq.viewmodel.MapViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MapUnitTest {

    @Test
    fun mapViewModel_loadsMarkersAndRecalculatesDistances() {
        val sampleMarkers = listOf(
            MapMarkerItem(id = "p1", name = "Durbar Marg Police Station", category = "Police", distanceKm = 0.5),
            MapMarkerItem(id = "a1", name = "Bir Hospital ALS Unit", category = "Ambulance", distanceKm = 1.8),
            MapMarkerItem(id = "h1", name = "Bir Hospital", category = "Hospital", distanceKm = 2.4),
            MapMarkerItem(id = "al1", name = "Kanti Path Traffic Alert", category = "Alert", distanceKm = 0.6)
        )
        val fakeRepo = object : MapRepository {
            override fun getMapData(callback: (Boolean, MapStateModel, String) -> Unit) {
                callback(
                    true,
                    MapStateModel(
                        markers = sampleMarkers,
                        selectedMarkerId = "a1"
                    ),
                    "Loaded"
                )
            }

            override fun recalculateMarkerDistances(
                userLat: Double,
                userLng: Double,
                markers: List<MapMarkerItem>
            ): List<MapMarkerItem> {
                return markers.map { it.copy(distanceKm = 1.1) }
            }
        }

        val vm = MapViewModel(fakeRepo)
        var loadedState: MapStateModel? = null
        vm.getMapData { ok, state, _ ->
            assertTrue(ok)
            loadedState = state
        }

        assertEquals(4, loadedState?.markers?.size)
        assertEquals("a1", loadedState?.selectedMarkerId)

        val recalculated = vm.recalculateMarkerDistances(27.71, 85.31, sampleMarkers)
        assertTrue(recalculated.all { it.distanceKm == 1.1 })
    }
}
