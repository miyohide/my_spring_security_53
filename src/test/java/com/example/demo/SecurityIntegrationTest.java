package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Spring Security 5.3の認証機能をテスト
 */
@SpringBootTest
@AutoConfigureMockMvc
public class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * テスト1: 正しいユーザーとパスワードで認証成功
     */
    @Test
    public void testLoginWithValidCredentials_Success() throws Exception {
        mockMvc.perform(formLogin("/login")
                .user("user")
                .password("password"))
                .andExpect(authenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));
    }

    /**
     * テスト2: adminユーザーでも認証成功
     */
    @Test
    public void testLoginWithAdminCredentials_Success() throws Exception {
        mockMvc.perform(formLogin("/login")
                .user("admin")
                .password("admin"))
                .andExpect(authenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));
    }

    /**
     * テスト3: 誤ったパスワードで認証失敗
     */
    @Test
    public void testLoginWithInvalidPassword_Failure() throws Exception {
        mockMvc.perform(formLogin("/login")
                .user("user")
                .password("wrongpassword"))
                .andExpect(unauthenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    /**
     * テスト4: 存在しないユーザーで認証失敗
     */
    @Test
    public void testLoginWithNonexistentUser_Failure() throws Exception {
        mockMvc.perform(formLogin("/login")
                .user("nonexistent")
                .password("password"))
                .andExpect(unauthenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    /**
     * テスト5: 空のパスワードで認証失敗
     */
    @Test
    public void testLoginWithEmptyPassword_Failure() throws Exception {
        mockMvc.perform(formLogin("/login")
                .user("user")
                .password(""))
                .andExpect(unauthenticated())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    /**
     * テスト6: 未認証でTodoページにアクセスするとログインページにリダイレクト
     */
    @Test
    public void testAccessTodosWithoutAuthentication_RedirectToLogin() throws Exception {
        mockMvc.perform(get("/todos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    /**
     * テスト7: 認証済みユーザーはTodoページにアクセス可能
     */
    @Test
    @WithMockUser(username = "user")
    public void testAccessTodosWithAuthentication_Success() throws Exception {
        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(view().name("todos"));
    }

    /**
     * テスト8: ログインページは誰でもアクセス可能
     */
    @Test
    public void testAccessLoginPage_Success() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }
}
