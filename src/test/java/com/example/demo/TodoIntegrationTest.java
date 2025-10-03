package com.example.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Todo機能の統合テスト
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TodoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    public void setUp() {
        // 各テスト前にデータをクリア
        todoRepository.deleteAll();
    }

    /**
     * テスト1: 必要な項目を入力したらTodoが作成される
     */
    @Test
    @WithMockUser(username = "user")
    public void testCreateTodoWithRequiredFields_Success() throws Exception {
        // テスト前のTodo数を確認
        long countBefore = todoRepository.count();

        // Todoを作成
        mockMvc.perform(post("/todos")
                .with(csrf())
                .param("title", "テストTodo")
                .param("description", "これはテストです"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));

        // Todoが作成されたことを確認
        long countAfter = todoRepository.count();
        assertThat(countAfter).isEqualTo(countBefore + 1);

        // 作成されたTodoの内容を確認
        List<Todo> todos = todoRepository.findByUsername("user");
        assertThat(todos).hasSize(1);
        Todo createdTodo = todos.get(0);
        assertThat(createdTodo.getTitle()).isEqualTo("テストTodo");
        assertThat(createdTodo.getDescription()).isEqualTo("これはテストです");
        assertThat(createdTodo.isCompleted()).isFalse();
        assertThat(createdTodo.getUsername()).isEqualTo("user");
    }

    /**
     * テスト2: タイトルのみでTodoが作成される（説明は任意）
     */
    @Test
    @WithMockUser(username = "user")
    public void testCreateTodoWithTitleOnly_Success() throws Exception {
        mockMvc.perform(post("/todos")
                .with(csrf())
                .param("title", "タイトルのみのTodo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));

        List<Todo> todos = todoRepository.findByUsername("user");
        assertThat(todos).hasSize(1);
        assertThat(todos.get(0).getTitle()).isEqualTo("タイトルのみのTodo");
        assertThat(todos.get(0).getDescription()).isNullOrEmpty();
    }

    /**
     * テスト3: 選択したTodoを完了にできる
     */
    @Test
    @WithMockUser(username = "user")
    public void testToggleTodoToComplete_Success() throws Exception {
        // Todoを事前に作成
        Todo todo = new Todo("完了テスト", "完了状態をテスト", "user");
        todo = todoRepository.save(todo);

        // 初期状態は未完了
        assertThat(todo.isCompleted()).isFalse();

        // 完了状態に変更
        mockMvc.perform(post("/todos/" + todo.getId() + "/toggle")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));

        // 完了状態になったことを確認
        Todo updatedTodo = todoRepository.findById(todo.getId()).orElseThrow();
        assertThat(updatedTodo.isCompleted()).isTrue();
    }

    /**
     * テスト4: 完了したTodoを未完了に戻せる
     */
    @Test
    @WithMockUser(username = "user")
    public void testToggleTodoToIncomplete_Success() throws Exception {
        // 完了状態のTodoを作成
        Todo todo = new Todo("トグルテスト", "完了と未完了を切り替え", "user");
        todo.setCompleted(true);
        todo = todoRepository.save(todo);

        // 完了状態であることを確認
        assertThat(todo.isCompleted()).isTrue();

        // 未完了状態に変更
        mockMvc.perform(post("/todos/" + todo.getId() + "/toggle")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));

        // 未完了状態になったことを確認
        Todo updatedTodo = todoRepository.findById(todo.getId()).orElseThrow();
        assertThat(updatedTodo.isCompleted()).isFalse();
    }

    /**
     * テスト5: 選択したTodoを削除できる
     */
    @Test
    @WithMockUser(username = "user")
    public void testDeleteTodo_Success() throws Exception {
        // Todoを事前に作成
        Todo todo = new Todo("削除テスト", "削除をテスト", "user");
        todo = todoRepository.save(todo);
        Long todoId = todo.getId();

        // Todoが存在することを確認
        assertThat(todoRepository.existsById(todoId)).isTrue();

        // Todoを削除
        mockMvc.perform(post("/todos/" + todoId + "/delete")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));

        // Todoが削除されたことを確認
        assertThat(todoRepository.existsById(todoId)).isFalse();
    }

    /**
     * テスト6: 複数のTodoを作成し、正しく表示される
     */
    @Test
    @WithMockUser(username = "user")
    public void testCreateMultipleTodos_Success() throws Exception {
        // 3つのTodoを作成
        mockMvc.perform(post("/todos")
                .with(csrf())
                .param("title", "Todo 1"));

        mockMvc.perform(post("/todos")
                .with(csrf())
                .param("title", "Todo 2"));

        mockMvc.perform(post("/todos")
                .with(csrf())
                .param("title", "Todo 3"));

        // 3つのTodoが作成されたことを確認
        List<Todo> todos = todoRepository.findByUsername("user");
        assertThat(todos).hasSize(3);
    }

    /**
     * テスト7: ユーザーごとにTodoが分離される
     */
    @Test
    @WithMockUser(username = "user")
    public void testTodosAreSeparatedByUser() throws Exception {
        // userのTodoを作成
        Todo userTodo = new Todo("User's Todo", "user用", "user");
        todoRepository.save(userTodo);

        // adminのTodoを作成
        Todo adminTodo = new Todo("Admin's Todo", "admin用", "admin");
        todoRepository.save(adminTodo);

        // userのTodoのみ取得できることを確認
        List<Todo> userTodos = todoRepository.findByUsername("user");
        assertThat(userTodos).hasSize(1);
        assertThat(userTodos.get(0).getTitle()).isEqualTo("User's Todo");

        // adminのTodoのみ取得できることを確認
        List<Todo> adminTodos = todoRepository.findByUsername("admin");
        assertThat(adminTodos).hasSize(1);
        assertThat(adminTodos.get(0).getTitle()).isEqualTo("Admin's Todo");
    }

    /**
     * テスト8: 認証なしではTodoを作成できない
     */
    @Test
    public void testCreateTodoWithoutAuthentication_Failure() throws Exception {
        mockMvc.perform(post("/todos")
                .with(csrf())
                .param("title", "未認証Todo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        // Todoが作成されていないことを確認
        assertThat(todoRepository.count()).isEqualTo(0);
    }

    /**
     * テスト9: CSRFトークンなしではTodoを作成できない
     */
    @Test
    @WithMockUser(username = "user")
    public void testCreateTodoWithoutCsrf_Failure() throws Exception {
        mockMvc.perform(post("/todos")
                .param("title", "CSRFなしTodo"))
                .andExpect(status().isForbidden());

        // Todoが作成されていないことを確認
        assertThat(todoRepository.count()).isEqualTo(0);
    }
}
