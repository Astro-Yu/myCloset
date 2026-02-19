package com.yush.mycloset.item.presentation;

import com.yush.mycloset.auth.presentation.LoginUserId;
import com.yush.mycloset.global.dto.response.SuccessResponse;
import com.yush.mycloset.item.application.ItemService;
import com.yush.mycloset.item.dto.request.ItemCreateRequest;
import com.yush.mycloset.item.dto.request.ItemUpdateRequest;
import com.yush.mycloset.item.dto.response.ItemCreateResponse;
import com.yush.mycloset.item.dto.response.ItemResponse;
import com.yush.mycloset.item.dto.response.ItemUpdateResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @GetMapping
    public ResponseEntity<SuccessResponse<List<ItemResponse>>> getItems(
            @LoginUserId Long userId
    ) {

        List<ItemResponse> responses = itemService.getAllItems(userId);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, responses));
    }

    @GetMapping(params = "category")
    public ResponseEntity<SuccessResponse<List<ItemResponse>>> getItemsByCategory(
            @RequestParam String category,
            @LoginUserId Long userId
    ) {
        List<ItemResponse> responses = itemService.getItemsByCategory(category, userId);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, responses));
    }

    @GetMapping("/recent")
    public ResponseEntity<SuccessResponse<List<ItemResponse>>> getRecentItems(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @LoginUserId Long userId
    ) {
        List<ItemResponse> responses = itemService.getRecentItems(pageable, userId);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, responses));
    }

    @PostMapping
    public ResponseEntity<SuccessResponse<ItemCreateResponse>> createItem(
            @RequestBody @Valid ItemCreateRequest request,
            @LoginUserId Long userId
    ) {
        ItemCreateResponse response = itemService.createItem(request, userId);
        HttpStatus status = HttpStatus.CREATED;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, response));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SuccessResponse<ItemUpdateResponse>> updateItem(
            @RequestBody @Valid ItemUpdateRequest request,
            @PathVariable Long id,
            @LoginUserId Long userId
    ) {
        ItemUpdateResponse response = itemService.updateItem(request, id, userId);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse<Void>> deleteItem(@PathVariable Long id, @LoginUserId Long userId) {
        itemService.deleteItem(id, userId);
        HttpStatus status = HttpStatus.NO_CONTENT;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, null));
    }
}
