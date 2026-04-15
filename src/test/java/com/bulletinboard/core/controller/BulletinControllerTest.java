package com.bulletinboard.core.controller;

import com.bulletinboard.core.dto.request.BulletinRequest;
import com.bulletinboard.core.dto.response.BulletinResponse;
import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.mapper.BulletinMapper;
import com.bulletinboard.core.service.BulletinService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class BulletinControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BulletinService bulletinService;

    @Mock
    private BulletinMapper bulletinMapper;

    @InjectMocks
    private BulletinController bulletinController;

    private ObjectMapper objectMapper = new ObjectMapper();
    private Bulletin bulletin;
    private BulletinResponse bulletinResponse;
    private BulletinRequest bulletinRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(bulletinController).build();

        bulletin = Bulletin.builder()
                .id(1L)
                .title("Test Bulletin")
                .description("Test Description")
                .price(1000.0)
                .contacts("+79991234567")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        bulletinResponse = BulletinResponse.builder()
                .id(1L)
                .title("Test Bulletin")
                .description("Test Description")
                .price(1000.0)
                .contacts("+79991234567")
                .userId(1L)
                .userName("Test User")
                .categoryId(1L)
                .categoryName("Test Category")
                .views(0)
                .commentCount(0L)
                .imageUrls(Collections.emptyList())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        bulletinRequest = new BulletinRequest();
        bulletinRequest.setTitle("Test Bulletin");
        bulletinRequest.setDescription("Test Description");
        bulletinRequest.setPrice(1000.0);
        bulletinRequest.setContacts("+79991234567");
        bulletinRequest.setCategoryId(1L);
    }

    @Test
    void getBulletinById_Success() throws Exception {
        when(bulletinService.findById(1L)).thenReturn(bulletin);
        when(bulletinMapper.toResponse(bulletin)).thenReturn(bulletinResponse);

        mockMvc.perform(get("/api/bulletins/public/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Bulletin"));
    }
}