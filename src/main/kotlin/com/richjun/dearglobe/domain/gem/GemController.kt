package com.richjun.dearglobe.domain.gem

import com.richjun.dearglobe.domain.gem.dto.*
import com.richjun.dearglobe.domain.user.CustomUserDetails
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/gems")
class GemController(
    private val gemService: GemService
) {

    @GetMapping("/packages")
    fun getGemPackages(): ResponseEntity<List<GemPackageResponse>> {
        return ResponseEntity.ok(gemService.getGemPackages())
    }

    @GetMapping("/balance")
    fun getGemBalance(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<GemBalanceResponse> {
        return ResponseEntity.ok(gemService.getGemBalance(userDetails.getEmail()))
    }

    @PostMapping("/purchase")
    fun purchaseGems(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: GemPurchaseRequest
    ): ResponseEntity<GemPurchaseResponse> {
        return ResponseEntity.ok(gemService.purchaseGems(userDetails.getEmail(), request))
    }

    @PostMapping("/use")
    fun useGems(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: GemUsageRequest
    ): ResponseEntity<GemUsageResponse> {
        return ResponseEntity.ok(gemService.useGems(userDetails.getEmail(), request))
    }

    @GetMapping("/transactions")
    fun getTransactions(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<List<GemTransactionResponse>> {
        return ResponseEntity.ok(gemService.getTransactions(userDetails.getEmail()))
    }

    @GetMapping("/letter-opening-stats")
    fun getLetterOpeningStats(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<LetterOpeningStatsResponse> {
        return ResponseEntity.ok(gemService.getLetterOpeningStats(userDetails.getEmail()))
    }

    @PostMapping("/open-letter")
    fun openLetter(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: OpenLetterRequest
    ): ResponseEntity<OpenLetterResponse> {
        return ResponseEntity.ok(gemService.openLetter(userDetails.getEmail(), request))
    }
} 