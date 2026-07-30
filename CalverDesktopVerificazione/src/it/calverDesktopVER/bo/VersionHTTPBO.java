package it.calverDesktopVER.bo;


import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import it.calverDesktopVER.utl.Costanti;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

public class VersionHTTPBO {

    // Metti qui dove si trova il tuo truststore
    private static final char[] TRUSTSTORE_PASSWORD = "certificato".toCharArray(); // 

    public static String checkVersion() {
        try {
            URL url = new URL("https://www.calver.it/version.do");

            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
            conn.setSSLSocketFactory(buildSslContextFromJks().getSocketFactory());

            conn.setReadTimeout(15000);
            conn.setConnectTimeout(15000);
            conn.setRequestMethod("POST");
            conn.setDoInput(true);
            conn.setDoOutput(true);

            // Se non mandi body, basta aprire/chiudere lo stream (fa partire handshake e request)
            try (OutputStream os = conn.getOutputStream()) {
                // no body
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpsURLConnection.HTTP_OK) {

                String output;
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    output = br.readLine();
                }

                JSONParser parser = new JSONParser();
                JSONObject jsonObj = (JSONObject) parser.parse(output);
                String version = (String) jsonObj.get("DASMTARVER");

                if (!version.equals(Costanti.VERSION)) {
                    return "Versioni differenti: Disponibile [" + version + "] - In uso [" + Costanti.VERSION + "]";
                }
                return "OK_VER";
            } else {
                System.out.println("Connection Error: " + responseCode);
                // opzionale: leggi error stream per debug
                return null;
            }

        } catch (java.net.UnknownHostException uex) {
            System.out.println("connessione non disponibile");
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static SSLContext buildSslContextFromJks() throws Exception {

        // Carico il JKS dal classpath (dentro il JAR)
        InputStream is = VersionHTTPBO.class
                .getClassLoader()
                .getResourceAsStream("cert/myKeyStore.jks");

        if (is == null) {
            throw new FileNotFoundException(
                    "cert/myKeyStore.jks non trovato nel classpath (dentro il JAR)"
            );
        }

        KeyStore trustStore = KeyStore.getInstance("JKS");
        trustStore.load(is, TRUSTSTORE_PASSWORD);
        is.close();

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(
                TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, tmf.getTrustManagers(), null);

        return sslContext;
    }

}