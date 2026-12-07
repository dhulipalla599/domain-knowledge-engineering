package com.dke.ai_engineering.vector_search_and_embeddings;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class VectorSearchApiTest {

    @Autowired MockMvc mvc;

    private static final String NEW_DOC =
            "{\"title\":\"Linen settee\",\"body\":\"Two-seat settee in oatmeal linen.\",\"category\":\"furniture\"}";

    @Test
    void semanticSearchFindsTheSofaForACouchQuery() throws Exception {
        mvc.perform(post("/api/search").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"small couch for my apartment\",\"topK\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("hashed-bow-v1"))
                .andExpect(jsonPath("$.hits[0].externalId").value("SKU-1001"));
    }

    @Test
    void upsertIsIdempotentThenRetireTwiceIsConflict() throws Exception {
        mvc.perform(put("/api/documents/SKU-2001").contentType(MediaType.APPLICATION_JSON).content(NEW_DOC))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("INDEXED"))
                .andExpect(jsonPath("$.dimensions").value(256));
        mvc.perform(put("/api/documents/SKU-2001").contentType(MediaType.APPLICATION_JSON).content(NEW_DOC))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value("UNCHANGED"));

        mvc.perform(delete("/api/documents/SKU-2001")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETIRED"));
        mvc.perform(delete("/api/documents/SKU-2001")).andExpect(status().isConflict());
    }

    @Test
    void stopwordOnlyQueryIsRejectedWith422() throws Exception {
        mvc.perform(post("/api/search").contentType(MediaType.APPLICATION_JSON).content("{\"query\":\"the and of\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Query has no searchable terms after normalisation"));
    }

    @Test
    void topKOutOfRangeIsRejectedWith400() throws Exception {
        mvc.perform(post("/api/search").contentType(MediaType.APPLICATION_JSON).content("{\"query\":\"sofa\",\"topK\":500}"))
                .andExpect(status().isBadRequest());
    }
}
