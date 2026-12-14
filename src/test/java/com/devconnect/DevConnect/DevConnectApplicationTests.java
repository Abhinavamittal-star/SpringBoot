package com.devconnect.DevConnect;

import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DevConnectApplicationTests {
    @Autowired
    private MockMvc http;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @BeforeEach
    void clearDatabase() {
        projectRepository.deleteAll();
        developerRepository.deleteAll();
    }

    @Test
    void developerEndpointsPersistAndMapDtos() throws Exception {
        ApiResponse created = post("/api/v1/developers", developerJson(
                "Ada Lovelace", "ada@example.test", "+15550000001", "Builds thoughtful software.", 8,
                "[\"Java\",\"Spring\"]"));
        assertEquals(201, created.status());
        Long developerId = number(created.body(), "id");
        String createdAt = string(created.body(), "createdAt");
        assertTrue(created.body().contains("\"phoneNumber\":\"+15550000001\""));
        assertTrue(created.body().contains("\"yearsOfExperience\":8.0"));
        assertEquals(0, number(created.body(), "activeProjectCount"));

        ApiResponse developers = get("/api/v1/developers");
        assertEquals(200, developers.status());
        assertTrue(developers.body().contains("\"yearsOfExperience\":8.0"));
        assertTrue(!developers.body().contains("\"phoneNumber\""));
        assertEquals(200, get("/api/v1/developers/" + developerId).status());
        assertEquals(1, count(get("/api/v1/developers/search?skill=java").body(), "id"));
        ApiResponse noSkillMatch = get("/api/v1/developers/search?skill=missing");
        assertEquals(200, noSkillMatch.status());
        assertEquals("[]", noSkillMatch.body().trim());

        ApiResponse replaced = put(
                "/api/v1/developers/" + developerId,
                developerJson("Ada Byron", "ada@example.test", "+15550000001",
                        "Builds thoughtful software.", 9, "[\"Java\",\"Kotlin\"]"));
        assertEquals(200, replaced.status());
        assertEquals(developerId, number(replaced.body(), "id"));
        assertEquals(createdAt, string(replaced.body(), "createdAt"));

        ApiResponse patched = patch(
                "/api/v1/developers/" + developerId,
                "{\"name\":\"Ada Lovelace Byron\",\"githubUrl\":null}");
        assertEquals(200, patched.status());
        assertTrue(patched.body().contains("\"name\":\"Ada Lovelace Byron\""));
        assertTrue(patched.body().contains("\"email\":\"ada@example.test\""));
        assertTrue(patched.body().contains("\"githubUrl\":null"));
        assertEquals(400, patch("/api/v1/developers/" + developerId, "{\"name\":null}").status());

        ApiResponse duplicate = post("/api/v1/developers", developerJson(
                "Another Developer", "ADA@example.test", "+15550000002",
                "Creates reliable applications.", 2, "[\"Java\"]"));
        assertEquals(409, duplicate.status());
        assertEquals(404, get("/api/v1/developers/999999").status());
    }

    @Test
    void projectEndpointsPersistRelationshipsAndRespectPatchSemantics() throws Exception {
        Long ownerId = createDeveloper("Owner", "owner@example.test", "+15550000011");
        Long memberId = createDeveloper("Member", "member@example.test", "+15550000012");

        ApiResponse created = post("/api/v1/projects",
                projectJson("DevConnect API", "Find collaborators.", ownerId, List.of(memberId),
                        "[\"Java\",\"Spring\"]"));
        assertEquals(201, created.status());
        Long projectId = number(created.body(), "projectId");
        String createdAt = string(created.body(), "createdAt");
        assertEquals(ownerId, number(created.body(), "ownerId"));
        assertTrue(created.body().contains("\"developerId\":" + ownerId));
        assertTrue(created.body().contains("\"role\":\"OWNER\""));
        assertTrue(created.body().contains("\"developerId\":" + memberId));
        assertTrue(created.body().contains("\"role\":\"CONTRIBUTOR\""));

        assertEquals(1, count(get("/api/v1/projects").body(), "projectId"));
        assertTrue(!get("/api/v1/projects").body().contains("\"description\""));
        assertTrue(!get("/api/v1/projects").body().contains("\"members\""));
        assertEquals(200, get("/api/v1/projects/" + projectId).status());
        assertEquals(1, count(get("/api/v1/projects/search?skill=spring").body(), "projectId"));
        assertEquals(0, count(get("/api/v1/projects/search?skill=missing").body(), "projectId"));
        assertEquals(1, count(get("/api/v1/projects/developers/" + ownerId).body(), "projectId"));
        assertEquals(1, count(get("/api/v1/projects/developers/" + memberId).body(), "projectId"));
        assertEquals(404, get("/api/v1/projects/developers/999999").status());

        ApiResponse replaced = put("/api/v1/projects/" + projectId,
                projectJson("Updated API", "Full replacement.", ownerId, List.of(memberId),
                        "[\"Java\",\"PostgreSQL\"]"));
        assertEquals(200, replaced.status());
        assertEquals(projectId, number(replaced.body(), "projectId"));
        assertEquals(createdAt, string(replaced.body(), "createdAt"));
        assertEquals(ownerId, number(replaced.body(), "ownerId"));

        ApiResponse patched = patch("/api/v1/projects/" + projectId, "{\"description\":null}");
        assertEquals(200, patched.status());
        assertTrue(patched.body().contains("\"description\":null"));
        assertTrue(patched.body().contains("\"projectTitle\":\"Updated API\""));

        ApiResponse owner = get("/api/v1/developers/" + ownerId);
        assertEquals(1, number(owner.body(), "activeProjectCount"));
        ApiResponse member = get("/api/v1/developers/" + memberId);
        assertEquals(1, number(member.body(), "activeProjectCount"));
        assertEquals(404, get("/api/v1/projects/999999").status());

        ApiResponse duplicateProject = post("/api/v1/projects",
                projectJson("Updated API", "Duplicate title.", ownerId, List.of(memberId),
                        "[\"Java\"]"));
        assertEquals(409, duplicateProject.status());
    }

    private Long createDeveloper(String name, String email, String phoneNumber) throws Exception {
        ApiResponse response = post("/api/v1/developers",
                developerJson(name, email, phoneNumber, "Builds dependable software.", 3, "[\"Java\"]"));
        assertEquals(201, response.status());
        return number(response.body(), "id");
    }

    private String developerJson(
            String name,
            String email,
            String phoneNumber,
            String bio,
            int years,
            String skillsJson) {
        return """
                {
                  "name": "%s",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "%s",
                  "yearsOfExperience": %d,
                  "githubUrl": "https://github.com/%s",
                  "linkedinUrl": "https://linkedin.com/in/%s",
                  "skills": %s
                }
                """.formatted(name, email, phoneNumber, bio, years, name.replace(" ", ""), name.replace(" ", ""),
                skillsJson);
    }

    private String projectJson(
            String title,
            String description,
            Long ownerId,
            List<Long> memberIds,
            String skillsJson) {
        return """
                {
                  "projectTitle": "%s",
                  "description": "%s",
                  "ownerId": %d,
                  "members": %s,
                  "skills": %s,
                  "githubUrl": "https://github.com/devconnect/project"
                }
                """.formatted(title, description, ownerId, memberIds, skillsJson);
    }

    private ApiResponse get(String path) throws Exception {
        return perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(path));
    }

    private ApiResponse post(String path, String body) throws Exception {
        return perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(path)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ApiResponse put(String path, String body) throws Exception {
        return perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(path)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ApiResponse patch(String path, String body) throws Exception {
        return perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch(path)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ApiResponse perform(MockHttpServletRequestBuilder request) throws Exception {
        MvcResult result = http.perform(request).andReturn();
        return new ApiResponse(result.getResponse().getStatus(), result.getResponse().getContentAsString());
    }

    private Long number(String json, String field) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*(\\d+)").matcher(json);
        assertTrue(matcher.find(), "Missing numeric JSON field: " + field);
        return Long.parseLong(matcher.group(1));
    }

    private String string(String json, String field) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        assertTrue(matcher.find(), "Missing string JSON field: " + field);
        return matcher.group(1);
    }

    private int count(String json, String field) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:").matcher(json);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private record ApiResponse(int status, String body) {
        private ApiResponse {
            assertNotNull(body);
        }
    }
}
