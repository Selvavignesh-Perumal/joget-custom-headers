package org.joget.plugin.marketplace;

import org.joget.apps.app.model.PluginWebFilterAbstract;
import org.joget.plugin.base.SystemConfigurablePlugin;
import org.joget.apps.app.service.AppUtil;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class JogetCustomHeaderPlugin extends PluginWebFilterAbstract implements SystemConfigurablePlugin {

    @Override
    public String getName() {
        return "JogetCustomHeaderPlugin";
    }

    @Override
    public String getVersion() {
        return "8.2.0";
    }

    @Override
    public String getLabel() {
        return "Joget Custom Header Plugin";
    }

    @Override
    public String getDescription() {
        return "Add Custom Http Headers";
    }

    @Override
    public String getPropertyOptions() {
        return AppUtil.readPluginResource(getClassName(), "/properties/"+ getName() +".json", null, false, null);
    }

    @Override
    public String[] getUrlPatterns() {
        return new String[]{"/*", "/*/**"};
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        if (!isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        httpResponse = getUrlMapping(httpResponse);
        System.out.println("header filter: " + 2);

        filterChain.doFilter(httpRequest, httpResponse);
//        httpResponse.sendError(HttpServletResponse.SC_NOT_FOUND, "Short URL not found.");
    }


    private boolean isEnabled() {
        return "true".equalsIgnoreCase(getPropertyString("enabled"));
    }

    private HttpServletResponse getUrlMapping(HttpServletResponse httpServletResponse) {
        Object[] urlMappings = (Object[]) properties.get("headersMappings");

        Map mapping = null;
        if (urlMappings != null) {
            for (Object urlMapping : urlMappings) {

                mapping = (HashMap) urlMapping;
                String key = mapping.get("headerKey").toString();
                String value = mapping.get("headerValue").toString();

                httpServletResponse.setHeader(key, value);
            }
        }

        return httpServletResponse;
    }

}