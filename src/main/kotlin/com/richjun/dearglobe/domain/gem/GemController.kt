package com.richjun.dearglobe.domain.gem

import com.richjun.dearglobe.domain.gem.dto.*
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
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
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<GemBalanceResponse> {
        return ResponseEntity.ok(gemService.getGemBalance(userDetails.username))
    }

    @PostMapping("/purchase")
    fun purchaseGems(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: GemPurchaseRequest
    ): ResponseEntity<GemPurchaseResponse> {
        return ResponseEntity.ok(gemService.purchaseGems(userDetails.username, request))
    }

    @PostMapping("/use")
    fun useGems(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: GemUsageRequest
    ): ResponseEntity<GemUsageResponse> {
        return ResponseEntity.ok(gemService.useGems(userDetails.username, request))
    }

    @GetMapping("/transactions")
    fun getTransactions(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<List<GemTransactionResponse>> {
        return ResponseEntity.ok(gemService.getTransactions(userDetails.username))
    }

    @GetMapping("/letter-opening-stats")
    fun getLetterOpeningStats(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<LetterOpeningStatsResponse> {
        return ResponseEntity.ok(gemService.getLetterOpeningStats(userDetails.username))
    }

    @PostMapping("/open-letter")
    fun openLetter(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: OpenLetterRequest
    ): ResponseEntity<OpenLetterResponse> {
        return ResponseEntity.ok(gemService.openLetter(userDetails.username, request))
    }
} 