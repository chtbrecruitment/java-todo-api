package com.chtbrecruitment.javatodoapi;

import com.chtbrecruitment.javatodoapi.model.Todo;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TodoApiAcceptanceTests {

    private static final TypeReference<List<Todo>> TODO_LIST_TYPE = new TypeReference<>() {
    };

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getTodosReturnsSeededTodosWithUniqueIdsAndExpectedFields() throws Exception {
        List<Todo> todos = getTodos("/todos");

        assertTrue(todos.size() >= 3);
        assertTrue(todos.stream().allMatch(todo ->
                todo.userId() != null && todo.userId() > 0
                        && todo.id() != null && todo.id() > 0
                        && todo.title() != null && !todo.title().isBlank()
                        && todo.completed() != null));
        Set<Integer> ids = todos.stream().map(Todo::id).collect(Collectors.toSet());
        assertEquals(todos.size(), ids.size());
        assertTrue(todos.stream().filter(todo -> todo.userId() == 1).count() >= 2);
        assertTrue(todos.stream().anyMatch(todo -> todo.userId() == 2));
    }

    @Test
    void getTodosFiltersByUserId() throws Exception {
        List<Todo> originalTodos = getTodos("/todos");
        List<Todo> firstUsersTodos = getTodos("/todos?userId=1");
        List<Todo> secondUsersTodos = getTodos("/todos?userId=2");

        assertTrue(firstUsersTodos.size() >= 2);
        assertTrue(firstUsersTodos.stream().allMatch(todo -> todo.userId() == 1));
        assertFalse(secondUsersTodos.isEmpty());
        assertTrue(secondUsersTodos.stream().allMatch(todo -> todo.userId() == 2));
        assertEquals(originalTodos, getTodos("/todos"));
    }

    @Test
    void getTodoReturnsTheRequestedTodo() throws Exception {
        Todo expected = getTodos("/todos").get(0);

        MvcResult result = mockMvc.perform(get("/todos/{id}", expected.id()))
                .andExpect(status().isOk())
                .andReturn();

        Todo actual = objectMapper.readValue(result.getResponse().getContentAsString(), Todo.class);
        assertEquals(expected, actual);
    }

    @Test
    void createUpdatePatchAndDeleteTodoWorkEndToEnd() throws Exception {
        List<Todo> initialTodos = getTodos("/todos");
        Todo created = createTodo(9001, "Acceptance test todo", false);
        Todo secondCreated = createTodo(9001, "Second acceptance test todo", true);

        assertNotNull(created.id());
        assertTrue(created.id() > 0);
        assertNotNull(secondCreated.id());
        assertTrue(secondCreated.id() > 0);
        assertFalse(initialTodos.stream().anyMatch(todo -> todo.id().equals(created.id())));
        assertFalse(initialTodos.stream().anyMatch(todo -> todo.id().equals(secondCreated.id())));
        assertFalse(created.id().equals(secondCreated.id()));
        assertTrue(getTodos("/todos?userId=9001").containsAll(List.of(created, secondCreated)));

        mockMvc.perform(get("/todos/{id}", created.id()))
                .andExpect(status().isOk());

        MvcResult putResult = mockMvc.perform(put("/todos/{id}", created.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "userId", 9001,
                                "title", "Replaced todo",
                                "completed", true))))
                .andExpect(status().isOk())
                .andReturn();
        Todo replaced = objectMapper.readValue(putResult.getResponse().getContentAsString(), Todo.class);
        assertEquals(created.id(), replaced.id());
        assertEquals("Replaced todo", replaced.title());
        assertTrue(replaced.completed());

        MvcResult patchResult = mockMvc.perform(patch("/todos/{id}", created.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("title", "Patched todo"))))
                .andExpect(status().isOk())
                .andReturn();
        Todo patched = objectMapper.readValue(patchResult.getResponse().getContentAsString(), Todo.class);
        assertEquals(created.id(), patched.id());
        assertEquals("Patched todo", patched.title());
        assertEquals(9001, patched.userId());
        assertTrue(patched.completed());

        mockMvc.perform(delete("/todos/{id}", created.id()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/todos/{id}", created.id()))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/todos/{id}", secondCreated.id()))
                .andExpect(status().isNoContent());
    }

    @Test
    void unknownTodoIdsReturnNotFoundForAllItemOperations() throws Exception {
        int unknownId = Integer.MAX_VALUE;
        String validTodo = json(Map.of(
                "userId", 1,
                "title", "Does not get created",
                "completed", false));

        mockMvc.perform(get("/todos/{id}", unknownId))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/todos/{id}", unknownId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTodo))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/todos/{id}", unknownId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("title", "Unknown"))))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/todos/{id}", unknownId))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidTodoRequestsReturnBadRequest() throws Exception {
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "userId", 1,
                                "title", " ",
                                "completed", false))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "userId", 0,
                                "title", "Invalid user",
                                "completed", false))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("userId", 1, "title", "Missing completion"))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("title", " "))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/todos?userId=not-a-number"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void collectionEndpointPaginatesAfterFilteringAndReportsTotalCount() throws Exception {
        List<Todo> allTodos = getTodos("/todos");
        int totalCount = allTodos.size();
        assertTrue(totalCount >= 3);
        assertTrue(allTodos.get(0).id() < allTodos.get(1).id());
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", Integer.toString(totalCount)));

        List<Todo> firstPage = getTodos("/todos?_page=1&_limit=1");
        List<Todo> secondPage = getTodos("/todos?_page=2&_limit=1");
        assertEquals(1, firstPage.size());
        assertEquals(1, secondPage.size());
        assertFalse(firstPage.get(0).id().equals(secondPage.get(0).id()));

        MvcResult beyondLastPage = mockMvc.perform(get("/todos?_page=999&_limit=1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", Integer.toString(totalCount)))
                .andReturn();
        assertTrue(readTodos(beyondLastPage).isEmpty());

        List<Todo> firstPageDefaultPage = getTodos("/todos?_limit=1");
        assertEquals(firstPage, firstPageDefaultPage);

        MvcResult secondPageDefaultLimit = mockMvc.perform(get("/todos?_page=2"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", Integer.toString(totalCount)))
                .andReturn();
        assertEquals(Math.max(totalCount - 10, 0), readTodos(secondPageDefaultLimit).size());

        List<Todo> firstUsersTodos = getTodos("/todos?userId=1");
        MvcResult filteredPage = mockMvc.perform(get("/todos?userId=1&_page=1&_limit=1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", Integer.toString(firstUsersTodos.size())))
                .andReturn();
        List<Todo> filteredTodos = readTodos(filteredPage);
        assertEquals(1, filteredTodos.size());
        assertEquals(1, filteredTodos.get(0).userId());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "_page=0",
            "_page=-1",
            "_page=not-a-number",
            "_limit=0",
            "_limit=-1",
            "_limit=not-a-number"
    })
    void invalidPaginationParametersReturnBadRequest(String query) throws Exception {
        mockMvc.perform(get("/todos?" + query))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://localhost:5173", "http://localhost:5174"})
    void allowsLocalBrowserOrigins(String origin) throws Exception {
        mockMvc.perform(options("/todos")
                        .header(HttpHeaders.ORIGIN, origin)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin));
    }

    private Todo createTodo(int userId, String title, boolean completed) throws Exception {
        MvcResult result = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "userId", userId,
                                "title", title,
                                "completed", completed))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), Todo.class);
    }

    private List<Todo> getTodos(String path) throws Exception {
        MvcResult result = mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andReturn();
        return readTodos(result);
    }

    private List<Todo> readTodos(MvcResult result) throws Exception {
        return objectMapper.readValue(result.getResponse().getContentAsString(), TODO_LIST_TYPE);
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
