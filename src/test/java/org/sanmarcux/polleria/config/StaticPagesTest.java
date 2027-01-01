package org.sanmarcux.polleria.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.sanmarcux.polleria.Accounts;
import org.sanmarcux.polleria.IntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.test.web.servlet.MockMvc;

/** There is no JavaScript tooling, so this is what notices a renamed or missing file. */
@IntegrationTest
class StaticPagesTest {

    /** Links and assets in HTML, imports in JavaScript, files in CSS, and images in the sample menu. */
    private static final Pattern REFERENCE = Pattern.compile(
            "(?:href|src)=\"(/[^\"#]*)\"|from '(\\.{1,2}/[^']+)'|url\\((/[^)]+)\\)|'(/(?:img/)?[\\w/-]+\\.(?:html|svg))'");

    @Autowired
    private MockMvc mvc;

    @Test
    void everyFileThatThePagesUseIsPublicAndExists() throws Exception {
        var pending = new ArrayDeque<>(pages());
        var seen = new TreeSet<>(pending);
        var missing = new TreeMap<String, Integer>();

        for (var path = pending.poll(); path != null; path = pending.poll()) {
            var response = mvc.perform(get(path)).andReturn().getResponse();
            if (response.getStatus() != 200) {
                missing.put(path, response.getStatus());
            }
            if (path.matches("/(?!webjars/).*\\.(html|js|css)")) {
                references(path, response.getContentAsString(StandardCharsets.UTF_8)).stream()
                        .filter(seen::add).forEach(pending::add);
            }
        }

        assertThat(missing).isEmpty();
        assertThat(seen).contains("/webjars/bootstrap/css/bootstrap.min.css", "/js/api/api-client.js");
    }

    @Test
    void everyImageOfTheSampleMenuExists() throws Exception {
        var script = new String(getClass().getResourceAsStream("/db/sample/R__sample_menu.sql").readAllBytes(),
                StandardCharsets.UTF_8);

        var images = references("/", script);

        assertThat(images).isNotEmpty();
        for (var image : images) {
            assertThat(mvc.perform(get(image)).andReturn().getResponse().getStatus()).as(image).isEqualTo(200);
        }
    }

    @Test
    void visitorsAndCustomersStartOnTheMenu() throws Exception {
        mvc.perform(get("/")).andExpect(forwardedUrl("/index.html"));
        mvc.perform(get("/").session(Accounts.customer(mvc, "ana@example.com")))
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void theAdministratorStartsOnTheDashboard() throws Exception {
        mvc.perform(get("/").session(Accounts.administrator(mvc, "admin@example.com")))
                .andExpect(redirectedUrl("/admin/dashboard.html"));
    }

    private static List<String> pages() throws Exception {
        var pages = new PathMatchingResourcePatternResolver().getResources("classpath:/static/**/*.html");
        return List.of(pages).stream().map(page -> {
            var file = page.getDescription().replace('\\', '/').replaceFirst("].*", "");
            return file.substring(file.indexOf("/static/") + "/static".length());
        }).toList();
    }

    private static List<String> references(String path, String text) {
        return REFERENCE.matcher(text).results()
                .map(match -> IntStream.rangeClosed(1, match.groupCount())
                        .mapToObj(match::group).filter(Objects::nonNull).findFirst().orElseThrow())
                .map(reference -> URI.create(path).resolve(reference).getPath())
                .distinct().toList();
    }
}
