<!DOCTYPE html>
<html lang="es">
<head>
 <meta charset="UTF-8">
 <meta name="viewport" content="width=device-width, initial-scale=1.0">
 <title>Mapa de Estaciones Valenbisi</title>
 <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
 <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
 <style>
        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background-color: #f5f5f5;
        }

        h1 {
            background-color: #000;
            color: #fff;
            font-size: 20px;
            font-weight: normal;
            margin: 0;
            padding: 14px 20px;
            border-bottom: 3px solid #FF6600;
        }

        #barra-filtro {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            padding: 8px 16px;
            background: #fff;
            border-bottom: 1px solid #ddd;
        }

        #filtro-busqueda {
            padding: 6px 12px;
            border: 1px solid #ccc;
            border-radius: 4px;
            font-size: 0.85rem;
            width: 260px;
            outline: none;
        }

        #filtro-busqueda:focus {
            border-color: #FF6600;
        }

        #btn-limpiar {
            padding: 6px 14px;
            background-color: #FF6600;
            color: #fff;
            border: none;
            border-radius: 4px;
            font-size: 0.85rem;
            cursor: pointer;
        }

        #btn-limpiar:hover {
            background-color: #000;
        }

        #leyenda {
            display: flex;
            justify-content: center;
            gap: 20px;
            padding: 6px;
            background: #fff;
            border-bottom: 1px solid #ddd;
            font-size: 0.78rem;
            color: #555;
        }
        #map {
            height: calc(100vh - 120px);
            width: 100%;
        }

        #btn-volver {
            display: block;
            position: fixed;
            bottom: 0;
            left: 0;
            width: 100%;
            padding: 12px;
            background-color: #000;
            color: #fff;
            font-size: 0.9rem;
            text-decoration: none;
            text-align: center;
            border-top: 3px solid #FF6600;
            z-index: 999;
        }

        #btn-volver:hover {
            background-color: #FF6600;
        }
    </style>
</head>
<body>
 <h1>Mapeo de Bicicletas en Valencia</h1>
 <div id="barra-filtro">
     <input type="text" id="filtro-busqueda" placeholder="🔍 Buscar por dirección...">
     <button id="btn-limpiar">Limpiar</button>

 </div>
 <div id="map"></div>
 
 <a href="index.php" id="btn-volver">← Volver al listado</a>
 <script>
 // Inicializa el mapa centrado en Valencia
 var map = L.map('map').setView([39.4697, -0.3774], 14); // Un pelín más centrado y con más zoom

 // Capa base de OpenStreetMap (Corregido el salto de línea que rompía el código)
 L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
 attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
 }).addTo(map);

 // Función para definir el color del marcador según las bicicletas disponibles
 function getMarkerColor(available) {
 if (available < 5) {
 return 'red';
 } else if (available >= 5 && available < 10) {
 return 'orange';
 } else if (available >= 10 && available < 20) {
 return 'yellow';
 } else {
 return 'green';
 }
 }
 // Agrego un array que se va a modificar segun lo que busque
 var todosLosMarcadores = [];
 // Cargar el archivo data.json
 fetch('data.json')
 .then(response => {
 if (!response.ok) {
 throw new Error(`Error al cargar data.json: ${response.statusText}`);
 }
 return response.json();
 })
 .then(data => {
	// Aqui he cambiado la forma en que se manejan los datos para poder filtrar
	Object.entries(data).forEach(([numero, station]) => {
	    const { latitude, longitude, address, available, free, total, open } = station;
	    if (latitude && longitude) {
	        const marker = L.circleMarker([latitude, longitude], {
	            color: '#fff',
	            fillColor: getMarkerColor(available, open),
	            weight: 1,
	            radius: 8,
	            fillOpacity: 0.85
	        })
	        .addTo(map)
	        .bindPopup(`
	            <strong>${address}</strong><br>
	            Disponibles: ${available} &nbsp;·&nbsp; Libres: ${free} &nbsp;·&nbsp; Total: ${total}
	        `);

	        todosLosMarcadores.push({ marker, address: address.toLowerCase() });
	    }
	});
 })
 .catch(error => {
 console.error('Error cargando los datos:', error);
 });
 
 // Este es el filtro de búsqueda, un listener que modifica según lo ingresado en el input. modifica el array de todos los marcadores.
         document.getElementById('filtro-busqueda').addEventListener('input', function () {
             const texto = this.value.toLowerCase().trim();
             todosLosMarcadores.forEach(({ marker, address }) => {
                 if (address.includes(texto)) marker.addTo(map);
                 else marker.remove();
             });
         });

         document.getElementById('btn-limpiar').addEventListener('click', function () {
             document.getElementById('filtro-busqueda').value = '';
             todosLosMarcadores.forEach(({ marker }) => marker.addTo(map));
         });
 </script>
</body>
</html>