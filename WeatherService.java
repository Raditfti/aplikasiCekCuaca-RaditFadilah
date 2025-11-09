
package appcuaca;

import java.io.*;
import java.net.*;
import java.util.regex.*;

public class WeatherService {

    // TODO: Ganti API_KEY di bawah dengan API key OpenWeatherMap milikmu sebelum menjalankan.
    private static final String API_KEY = "YOUR_API_KEY_HERE";

    public static WeatherData getWeather(String kota) {
        try {
            String encoded = URLEncoder.encode(kota, "UTF-8");
            String urlStr = "https://api.openweathermap.org/data/2.5/weather?q=" + encoded
                    + "&appid=" + API_KEY + "&units=metric";
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);

            int status = conn.getResponseCode();
            InputStream is = (status >= 200 && status < 400) ? conn.getInputStream() : conn.getErrorStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();

            String json = sb.toString();

            // Simple parsing (no external JSON lib). Extract weather[0].main and main.temp
            String kondisi = extractJsonField(json, ""main"\s*:\s*"(.*?)"", 1);
            if (kondisi == null) {
                // try nested weather main parsing
                Pattern p = Pattern.compile("\"weather\"\s*:\s*\[.*?\{.*?\"main\"\s*:\s*\"(.*?)\".*?\}.*?\]", Pattern.DOTALL);
                Matcher m = p.matcher(json);
                if (m.find()) kondisi = m.group(1);
            }

            String suhuStr = null;
            Pattern p2 = Pattern.compile("\"temp\"\s*:\s*([0-9.+-Ee]+)");
            Matcher m2 = p2.matcher(json);
            if (m2.find()) suhuStr = m2.group(1);

            double suhu = suhuStr != null ? Double.parseDouble(suhuStr) : 0.0;

            String ikon = "berawan";
            if (kondisi != null) {
                if (kondisi.equalsIgnoreCase("Clear")) ikon = "cerah";
                else if (kondisi.equalsIgnoreCase("Rain") || kondisi.equalsIgnoreCase("Drizzle") || kondisi.equalsIgnoreCase("Thunderstorm")) ikon = "hujan";
                else if (kondisi.equalsIgnoreCase("Clouds")) ikon = "berawan";
            }

            return new WeatherData(kota, kondisi != null ? kondisi : "-", Math.round(suhu*10.0)/10.0, ikon);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String extractJsonField(String text, String regex, int group) {
        Pattern p = Pattern.compile(regex);
        Matcher m = p.matcher(text);
        if (m.find()) return m.group(group);
        return null;
    }
}
