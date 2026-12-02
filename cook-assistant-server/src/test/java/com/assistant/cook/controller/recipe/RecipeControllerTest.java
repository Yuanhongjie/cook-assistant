package com.assistant.cook.controller.recipe;

import com.assistant.cook.common.auth.JwtTokenProvider;
import com.assistant.cook.common.dto.PageReqDTO;
import com.assistant.cook.dto.recipe.RecipePageReqDTO;
import com.assistant.cook.dto.recipe.RecipeStateRespDTO;
import com.assistant.cook.service.RecipeService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 菜谱接口测试:约定 HTTP 一律 200,错误语义由返回体 code 表达;/recipe 不在白名单需带 token。
 * service 已由 RecipeServiceImplTest 覆盖,这里只验证路由、参数绑定与鉴权。
 */
@SpringBootTest
@AutoConfigureMockMvc
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /** /recipe 不在白名单,测试请求统一携带合法 token 以通过鉴权 */
    private MockHttpServletRequestBuilder withAuth(MockHttpServletRequestBuilder builder) {
        return builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtTokenProvider.createToken(1L, 2L));
    }

    /** 最小合法请求体:只有必填的标题 */
    private String bodyWithTitle(String title) {
        return """
                {"title":"%s"}""".formatted(title);
    }

    @Test
    void createReturnsCodeZeroWithRecipeId() throws Exception {
        given(recipeService.create(any(), eq(1L))).willReturn(101L);

        mockMvc.perform(withAuth(post("/recipe"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyWithTitle("酸辣土豆丝")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(101));
    }

    @Test
    void createWithoutTitleReturnsBadRequestCode() throws Exception {
        // 约定 HTTP 恒 200,校验失败由 body code=400 表达
        mockMvc.perform(withAuth(post("/recipe"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void createWithoutTokenReturnsUnauthorizedCode() throws Exception {
        // 约定 HTTP 恒 200,未登录由 body code=401 表达
        mockMvc.perform(post("/recipe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyWithTitle("酸辣土豆丝")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void publishRoutesToServiceAndReturnsState() throws Exception {
        LocalDateTime publishTime = LocalDateTime.of(2026, 12, 2, 12, 0);
        given(recipeService.publish(101L, 1L)).willReturn(new RecipeStateRespDTO(101L, 2, publishTime));

        mockMvc.perform(withAuth(post("/recipe/101/publish")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.recipeId").value(101))
                .andExpect(jsonPath("$.data.status").value(2))
                .andExpect(jsonPath("$.data.publishTime").isNotEmpty());
    }

    @Test
    void saveBindsWithRecipeIdAndBody() throws Exception {
        given(recipeService.save(eq(101L), any(), eq(1L)))
                .willReturn(new RecipeStateRespDTO(101L, 1, null));

        mockMvc.perform(withAuth(put("/recipe/101"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyWithTitle("改名后的标题")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.status").value(1));

        ArgumentCaptor<com.assistant.cook.dto.recipe.RecipeSaveReqDTO> captor =
                ArgumentCaptor.forClass(com.assistant.cook.dto.recipe.RecipeSaveReqDTO.class);
        verify(recipeService).save(eq(101L), captor.capture(), eq(1L));
        assertEquals("改名后的标题", captor.getValue().title());
    }

    @Test
    void deleteRoutesToService() throws Exception {
        mockMvc.perform(withAuth(delete("/recipe/101")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        verify(recipeService).delete(101L, 1L);
    }

    @Test
    void detailAndPageRouteToService() throws Exception {
        given(recipeService.detail(101L, 1L)).willReturn(null);
        mockMvc.perform(withAuth(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/recipe/101")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        verify(recipeService).detail(101L, 1L);

        mockMvc.perform(withAuth(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/recipe/page")
                        .param("categoryId", "1").param("keyword", "土豆")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        ArgumentCaptor<RecipePageReqDTO> queryCaptor = ArgumentCaptor.forClass(RecipePageReqDTO.class);
        verify(recipeService).pagePublished(queryCaptor.capture());
        RecipePageReqDTO query = queryCaptor.getValue();
        org.assertj.core.api.Assertions.assertThat(query.categoryId()).isEqualTo(1L);
        org.assertj.core.api.Assertions.assertThat(query.keyword()).isEqualTo("土豆");
        org.assertj.core.api.Assertions.assertThat(query.page()).isEqualTo(PageReqDTO.of(1, 10));

        mockMvc.perform(withAuth(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/recipe/my").param("status", "1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        verify(recipeService).my(1, PageReqDTO.of(1, 10), 1L);
    }
}
