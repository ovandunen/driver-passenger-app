package ao.ridehailing.passenger.core.map

import android.os.Bundle
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import ao.ridehailing.passenger.core.ui.theme.Ink3
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import ao.ridehailing.passenger.BuildConfig
import ao.ridehailing.passenger.core.ui.theme.Card
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

data class MapCar(val id: String, val lat: Double, val lng: Double)

private const val STREETS =
    "https://api.maptiler.com/maps/streets-v2-dark/style.json?key=${BuildConfig.MAPTILER_API_KEY}"

@Composable
fun PassengerMap(
    lat: Double,
    lng: Double,
    label: String,
    cars: List<MapCar> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val carsNow by rememberUpdatedState(cars)
    val targetNow by rememberUpdatedState(LatLng(lat, lng))
    val mapView = remember {
        MapLibre.getInstance(context, BuildConfig.MAPTILER_API_KEY, WellKnownTileServer.MapTiler)
        MapView(context)
    }
    DisposableEffect(lifecycle, mapView) {
        val observer = object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = mapView.onStart()
            override fun onResume(owner: LifecycleOwner) = mapView.onResume()
            override fun onPause(owner: LifecycleOwner) = mapView.onPause()
            override fun onStop(owner: LifecycleOwner) = mapView.onStop()
        }
        mapView.onCreate(Bundle())
        mapView.onStart()
        mapView.onResume()
        lifecycle.addObserver(observer)
        mapView.getMapAsync { map ->
            map.setStyle(Style.Builder().fromUri(STREETS)) { style ->
                style.addSource(GeoJsonSource("me"))
                style.addLayer(
                    CircleLayer("me-layer", "me").withProperties(
                        PropertyFactory.circleRadius(8f),
                        PropertyFactory.circleColor("#1A73E8"),
                        PropertyFactory.circleStrokeWidth(2f),
                        PropertyFactory.circleStrokeColor("#FFFFFF"),
                    ),
                )
                style.addSource(GeoJsonSource("cars"))
                style.addLayer(
                    CircleLayer("cars-layer", "cars").withProperties(
                        PropertyFactory.circleRadius(12f),
                        PropertyFactory.circleColor("#0E7C66"),
                        PropertyFactory.circleStrokeWidth(2f),
                        PropertyFactory.circleStrokeColor("#FFFFFF"),
                    ),
                )
                map.cameraPosition = CameraPosition.Builder().target(targetNow).zoom(14.0).build()
                drawCars(style, carsNow, targetNow)
            }
        }
        onDispose {
            lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }
    Box(modifier.fillMaxSize()) {
    AndroidView(
        factory = { mapView },
        modifier = Modifier.fillMaxSize(),
        update = { view ->
            view.getMapAsync { map ->
                val style = map.style ?: return@getMapAsync
                drawCars(style, carsNow, targetNow)
                map.cameraPosition = CameraPosition.Builder()
                    .target(targetNow)
                    .zoom(map.cameraPosition.zoom.coerceAtLeast(14.0))
                    .build()
            }
        },
    )
        Text(
            "© OpenStreetMap © CARTO",
            color = Ink3,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
        )
    }
}

private fun drawCars(style: Style, cars: List<MapCar>, target: LatLng) {
    style.getSourceAs<GeoJsonSource>("me")?.setGeoJson(Point.fromLngLat(target.longitude, target.latitude))
    val features = cars.map { Feature.fromGeometry(Point.fromLngLat(it.lng, it.lat)) }
    style.getSourceAs<GeoJsonSource>("cars")?.setGeoJson(FeatureCollection.fromFeatures(features))
}

@Composable
fun MapPin(color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawCircle(color, radius = size.minDimension / 2f)
        drawCircle(Card, radius = size.minDimension / 2f - 3.dp.toPx(), style = Stroke(width = 0f))
        drawCircle(Card, radius = size.minDimension / 2f - 3.dp.toPx())
        drawCircle(color, radius = size.minDimension / 5f)
    }
}

@Composable
fun DashedRoute(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawLine(
            color = ao.ridehailing.passenger.core.ui.theme.Primary,
            start = androidx.compose.ui.geometry.Offset(0f, size.height),
            end = androidx.compose.ui.geometry.Offset(size.width, 0f),
            strokeWidth = 3.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
        )
    }
}
