var map = null;
var markers = [];
var routeLine = null;
window.mapReady = false;

function createMap() {
    if (map !== null) return;
    map = L.map('map').setView([32.7765, -79.9311], 11);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap contributors'
    }).addTo(map);
    window.addEventListener('resize', function () { map.invalidateSize(); });
}

window.showLocations = function (locations) {
    createMap();
    markers.forEach(function (marker) { marker.remove(); });
    markers = [];
    if (routeLine !== null) { routeLine.remove(); routeLine = null; }
    var bounds = L.latLngBounds();
    locations.forEach(function (location) {
        var position = [location.latitude, location.longitude];
        // Treat addresses as text, including imported shelter labels.
        var popup = document.createElement('span');
        popup.textContent = location.address;
        markers.push(L.marker(position).addTo(map).bindPopup(popup));
        bounds.extend(position);
    });
    map.invalidateSize();
    if (locations.length === 1) map.setView(bounds.getCenter(), 14);
    else if (locations.length > 1) map.fitBounds(bounds, {padding: [40, 40], maxZoom: 14});
};

window.showRoute = function (points) {
    createMap();
    if (routeLine !== null) { routeLine.remove(); routeLine = null; }
    if (!points || points.length < 2) return;
    routeLine = L.polyline(points, {color: '#1565c0', weight: 5}).addTo(map);
    map.fitBounds(routeLine.getBounds(), {padding: [40, 40]});
};

try {
    createMap();
    window.mapReady = true;
} catch (error) {
    document.getElementById('map').textContent =
        'Unable to load the map. Check your internet connection, then click Reload map.';
}
