package app.util;

import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/** Configuration applicative chargee depuis les context-param de web.xml. */
public class AppConfig implements ServletContextListener {

    private static volatile Map<String, String> parameters = Collections.emptyMap();

    @Override
    public void contextInitialized(ServletContextEvent event) {

        Map<String, String> loaded = new LinkedHashMap<>();
        Enumeration<String> names = event.getServletContext().getInitParameterNames();

        while (names.hasMoreElements()) {
            String name = names.nextElement();
            loaded.put(name, event.getServletContext().getInitParameter(name));
        }

        parameters = Collections.unmodifiableMap(loaded);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        parameters = Collections.emptyMap();
    }

    public static String get(String key, String defaultValue) {

        String value = parameters.get(key);
        return value == null ? defaultValue : value;
    }

    public static String getRequired(String key) {

        String value = parameters.get(key);

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Parametre obligatoire absent de web.xml : " + key);
        }

        return value;
    }
}