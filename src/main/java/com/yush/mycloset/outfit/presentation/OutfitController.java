package com.yush.mycloset.outfit.presentation;

import com.yush.mycloset.auth.presentation.LoginUserId;
import com.yush.mycloset.global.dto.response.SuccessResponse;
import com.yush.mycloset.outfit.application.OutfitService;
import com.yush.mycloset.outfit.dto.request.OutfitCreateRequest;
import com.yush.mycloset.outfit.dto.request.OutfitItemsCreateRequest;
import com.yush.mycloset.outfit.dto.request.OutfitItemsDeleteRequest;
import com.yush.mycloset.outfit.dto.request.OutfitUpdateRequest;
import com.yush.mycloset.outfit.dto.response.OutfitCreateResponse;
import com.yush.mycloset.outfit.dto.response.OutfitResponse;
import com.yush.mycloset.outfit.dto.response.OutfitUpdateResponse;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/outfits")
@RequiredArgsConstructor
public class OutfitController {

    private final OutfitService outfitService;

    @GetMapping
    public ResponseEntity<SuccessResponse<List<OutfitResponse>>> getOutfits(@LoginUserId Long userId) {
        List<OutfitResponse> responses = outfitService.getAllOutfits(userId);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SuccessResponse<OutfitResponse>> getOutfit(@PathVariable Long id) {
        OutfitResponse response = outfitService.getOutfit(id);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, response));
    }

    @GetMapping("/recent")
    public ResponseEntity<SuccessResponse<List<OutfitResponse>>> getRecentOutfits(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @LoginUserId Long userId
    ) {
        List<OutfitResponse> responses = outfitService.getRecentOutfits(pageable, userId);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, responses));
    }

    @PostMapping
    public ResponseEntity<SuccessResponse<OutfitCreateResponse>> createOutfit(
            @RequestBody @Valid OutfitCreateRequest request,
            @LoginUserId Long userId
    ) {
        OutfitCreateResponse response = outfitService.createOutfit(request, userId);
        HttpStatus status = HttpStatus.CREATED;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, response));
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<SuccessResponse<OutfitUpdateResponse>> createOutfitItems(
            @RequestBody OutfitItemsCreateRequest request,
            @PathVariable Long id,
            @LoginUserId Long userId
    ) {
        OutfitUpdateResponse response = outfitService.updateOutfitItems(request, id, userId);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, response));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SuccessResponse<OutfitUpdateResponse>> updateOutfit(
            @RequestBody @Valid OutfitUpdateRequest request,
            @PathVariable Long id,
            @LoginUserId Long userId
    ) {
        OutfitUpdateResponse response = outfitService.updateOutfit(request, id, userId);
        HttpStatus status = HttpStatus.OK;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SuccessResponse<Void>> deleteOutfit(@PathVariable Long id, @LoginUserId Long userId) {
        outfitService.deleteOutfit(id, userId);
        HttpStatus status = HttpStatus.NO_CONTENT;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, null));
    }

    @DeleteMapping("/{id}/items")
    public ResponseEntity<SuccessResponse<Void>> deleteOutfitItems(
            @RequestBody OutfitItemsDeleteRequest request,
            @PathVariable Long id,
            @LoginUserId Long userId
    ) {
        outfitService.deleteOutfitItems(request, id, userId);
        HttpStatus status = HttpStatus.NO_CONTENT;

        return ResponseEntity.status(status).body(SuccessResponse.of(status, null));
    }
}
