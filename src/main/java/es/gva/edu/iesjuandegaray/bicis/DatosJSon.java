package es.gva.edu.iesjuandegaray.bicis;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

/**
 * @author Eva G.
 */
public class DatosJSon {

    private static String API_URL;

    private String datos = "";       // para mostrar en el jTextArea los datos de las estaciones
    private String[] values;         // para añadir los datos de las estaciones Valenbici a la BDD
    private int numEst;

    public DatosJSon(int nE) {
        numEst = nE;
        datos = "";

        API_URL = "https://geoportal.valencia.es/server/rest/services/OPENDATA/Trafico/MapServer/228/query"
                + "?where=1%3D1"
                + "&outFields=*"
                + "&returnGeometry=true"
                + "&f=json";

        values = new String[numEst];
        for (int i = 0; i < numEst; i++)
            values[i] = "";
    }

    public void mostrarDatos(int nE) {
        numEst = nE;
        datos = "";

        API_URL = "https://geoportal.valencia.es/server/rest/services/OPENDATA/Trafico/MapServer/228/query"
                + "?where=1%3D1"
                + "&outFields=*"
                + "&returnGeometry=true"
                + "&f=json";

        int number;
        String nombre;
        int bicis;
        int anclajes;
        double x, y;

        values = new String[numEst];
        for (int i = 0; i < numEst; i++)
            values[i] = "";

        double lon, lat;

        if (API_URL.isEmpty()) {
            setDatos(getDatos().concat("La URL de la API no está especificada."));
            return;
        }

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(API_URL);
            HttpResponse response = httpClient.execute(request);
            HttpEntity entity = response.getEntity();

            if (entity != null) {
                String result = EntityUtils.toString(entity);

                // Intentamos procesar la respuesta como JSON
                try {
                    JSONObject jsonObject = new JSONObject(result);
                    JSONArray features = jsonObject.getJSONArray("features");

                    // Añade aquí el Código para recorrer el vector de objetos JSON, con los datos de las estaciones y preparar el vector de
                    // valores (atributo values de esta clase).
                    // BUCLE SENCILLO
                    for (int i = 0; i < numEst && i < features.length(); i++) {
                        JSONObject feature    = features.getJSONObject(i);
                        JSONObject attributes = feature.getJSONObject("attributes");

                        // Extraemos campos del JSONObject, los aros de la cebolla. Los métodos me permiten poner un valor por defecto
                        number  = attributes.optInt("number", 0);
                        nombre  = attributes.optString("name", "Sin nombre");
                        bicis   = attributes.optInt("available", 0);
                        anclajes = attributes.optInt("free", 0);
                        // Obtengo "open", que es el estado
                        String openString = attributes.optString("open");
                        // uso un operador ternario para asegurarme que siempre va a estar el dato conforme a lo esperado
                        boolean operativo = openString.equalsIgnoreCase("T") ? true : false;

                        // Coordenadas geométricas (UTM)
                        x = 0;
                        y = 0;
                        // Valido que exista el dato
                        if (feature.has("geometry") && !feature.isNull("geometry")) {
                            JSONObject geometry = feature.getJSONObject("geometry");
                            x = geometry.optDouble("x", 0);
                            y = geometry.optDouble("y", 0);
                        }

                        // Conversión UTM → Lat/Lon
                        String coords = "";
                        String latStr = "0", lonStr = "0";
                        lat = 0;
                        lon = 0;

                        if (x != 0 && y != 0) {
                        	// Convierto a la Unidad de Medida solicitada
                            coords = ConversionGeoLongLat.conversion(x, y);
                            String[] partes = coords.split(",");
                            latStr = partes[0].trim();
                            lonStr = partes[1].trim();
                            lat = Double.parseDouble(latStr);
                            lon = Double.parseDouble(lonStr);
                        }

                        // Texto para el jTextArea
                        datos += "Estación: "              + nombre   + "\n";
                        datos += "Bicicletas disponibles: " + bicis    + "\n";
                        datos += "Espacios disponibles: "   + anclajes + "\n";
                        datos += "Ubicacion_lat: "          + latStr   + "\n";
                        datos += "Ubicacion_lon: "          + lonStr   + "\n";
                        datos += "---\n";

                        // Valor SQL para INSERT (sin id ni fecha, son AUTO_INCREMENT / DEFAULT)
                        // INSERT: estacion_id, direccion, bicis_disp, anclajes_libres, estado_op, ubicación(POINT)
                        values[i] = "(" + number + ", '"
                                + nombre.replace("'", "''") + "', "
                                + bicis + ", "
                                + anclajes + ", "
                                + operativo + ", "
                                + "ST_GeomFromText('POINT(" + lon + " " + lat + ")')"
                                + ")";
                    }

                } catch (org.json.JSONException e) {
                    // Si la respuesta no es un array JSON, imprimimos el mensaje de error
                    setDatos(getDatos().concat("Error al procesar los datos JSON: " + e.getMessage()));
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return;
    }

    /**
     * @return the datos
     */
    public String getDatos() {
        return datos;
    }

    /**
     * @param datos the datos to set
     */
    public void setDatos(String datos) {
        this.datos = datos;
    }

    /**
     * @return the values
     */
    public String[] getValues() {
        return values;
    }

    /**
     * @param values the values to set
     */
    public void setValues(String[] values) {
        this.values = values;
    }

    /**
     * @return the numEst
     */
    public int getNumEst() {
        return numEst;
    }

    /**
     * @param numEst the numEst to set
     */
    public void setNumEst(int numEst) {
        this.numEst = numEst;
    }
}
