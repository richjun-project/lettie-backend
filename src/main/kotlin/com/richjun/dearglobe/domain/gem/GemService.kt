package com.richjun.dearglobe.domain.gem

import com.richjun.dearglobe.domain.gem.dto.*
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.ForbiddenException
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Service
class GemService(
    private val gemTransactionRepository: GemTransactionRepository,
    private val gemPackageRepository: GemPackageRepository,
    private val letterOpeningStatRepository: LetterOpeningStatRepository,
    private val userRepository: UserRepository
) {

    companion object {
        const val GEMS_REQUIRED_PER_OPEN = 1
        const val FREE_OPENS_PER_DAY = 3
    }

    @Transactional(readOnly = true)
    fun getGemPackages(): List<GemPackageResponse> {
        val packages = gemPackageRepository.findByIsActiveTrue()
        return packages.map { pkg ->
            GemPackageResponse(
                id = pkg.id,
                name = pkg.name,
                amount = pkg.amount,
                price = pkg.price,
                bonusPercentage = pkg.bonusPercentage,
                isPopular = pkg.isPopular
            )
        }
    }

    @Transactional(readOnly = true)
    fun getGemBalance(email: String): GemBalanceResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val totalIncoming = gemTransactionRepository.getTotalIncoming(user.id) ?: 0
        val totalOutgoing = gemTransactionRepository.getTotalOutgoing(user.id) ?: 0
        val balance = totalIncoming - totalOutgoing
        
        val isFirstPurchase = gemTransactionRepository.countPurchaseTransactions(user.id) == 0L
        
        return GemBalanceResponse(balance, isFirstPurchase)
    }

    @Transactional
    fun purchaseGems(email: String, request: GemPurchaseRequest): GemPurchaseResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val gemPackage = gemPackageRepository.findById(request.packageId)
            .orElseThrow { NotFoundException("요청한 젬 패키지를 찾을 수 없습니다") }
        
        if (!gemPackage.isActive) {
            throw ForbiddenException("해당 젬 패키지는 현재 구매할 수 없습니다")
        }
        
        // 첫 구매 확인 및 보너스 계산
        val isFirstPurchase = gemTransactionRepository.countPurchaseTransactions(user.id) == 0L
        val bonusMultiplier = if (isFirstPurchase && gemPackage.bonusPercentage > 0) 2.0 else 1.0 + (gemPackage.bonusPercentage / 100.0)
        val totalAmount = (gemPackage.amount * bonusMultiplier).toInt()
        
        // 거래 기록 저장
        val transaction = GemTransaction(
            user = user,
            amount = totalAmount,
            type = GemTransactionType.PURCHASE,
            paymentId = request.paymentId
        )
        
        val savedTransaction = gemTransactionRepository.save(transaction)
        
        // 새 보유량 계산
        val totalIncoming = gemTransactionRepository.getTotalIncoming(user.id) ?: 0
        val totalOutgoing = gemTransactionRepository.getTotalOutgoing(user.id) ?: 0
        val newBalance = totalIncoming - totalOutgoing
        
        return GemPurchaseResponse(
            transactionId = savedTransaction.id,
            amount = totalAmount,
            newTotal = newBalance
        )
    }

    @Transactional
    fun useGems(email: String, request: GemUsageRequest): GemUsageResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        // 현재 보유량 확인
        val totalIncoming = gemTransactionRepository.getTotalIncoming(user.id) ?: 0
        val totalOutgoing = gemTransactionRepository.getTotalOutgoing(user.id) ?: 0
        val currentBalance = totalIncoming - totalOutgoing
        
        // 충분한 젬을 보유하고 있는지 확인
        if (currentBalance < request.amount) {
            return GemUsageResponse(success = false, newBalance = currentBalance)
        }
        
        // 거래 기록 저장
        val transaction = GemTransaction(
            user = user,
            amount = request.amount,
            type = GemTransactionType.USAGE
        )
        
        gemTransactionRepository.save(transaction)
        
        // 새 보유량 계산
        val newBalance = currentBalance - request.amount
        
        return GemUsageResponse(
            success = true,
            newBalance = newBalance
        )
    }

    @Transactional(readOnly = true)
    fun getTransactions(email: String): List<GemTransactionResponse> {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val transactions = gemTransactionRepository.findByUserId(user.id)
        
        return transactions.map { transaction ->
            GemTransactionResponse(
                id = transaction.id,
                amount = transaction.amount,
                type = transaction.type,
                createdAt = transaction.createdAt
            )
        }
    }

    @Transactional
    fun getLetterOpeningStats(email: String): LetterOpeningStatsResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        // 젬 잔액 계산
        val totalIncoming = gemTransactionRepository.getTotalIncoming(user.id) ?: 0
        val totalOutgoing = gemTransactionRepository.getTotalOutgoing(user.id) ?: 0
        val gemBalance = totalIncoming - totalOutgoing
        
        // 오늘 통계 가져오기
        val today = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT)
        var stats = letterOpeningStatRepository.findByUserIdAndDate(user.id, today)
        
        if (stats == null) {
            stats = LetterOpeningStat(
                user = user,
                freeOpensUsedToday = 0,
                adWatchedToday = false,
                date = today
            )
            letterOpeningStatRepository.save(stats)
        }
        
        return LetterOpeningStatsResponse(
            freeOpensLeft = FREE_OPENS_PER_DAY - stats.freeOpensUsedToday,
            totalFreeOpensPerDay = FREE_OPENS_PER_DAY,
            gems = gemBalance,
            gemsRequiredPerOpen = GEMS_REQUIRED_PER_OPEN,
            watchedAdToday = stats.adWatchedToday
        )
    }

    @Transactional
    fun openLetter(email: String, request: OpenLetterRequest): OpenLetterResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        // 오늘 통계 가져오기
        val today = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT)
        var stats = letterOpeningStatRepository.findByUserIdAndDate(user.id, today)
        
        if (stats == null) {
            stats = LetterOpeningStat(
                user = user,
                freeOpensUsedToday = 0,
                adWatchedToday = false,
                date = today
            )
            letterOpeningStatRepository.save(stats)
        }
        
        // 열기 방법에 따라 처리
        when (request.openMethod) {
            OpenMethod.FREE -> {
                // 무료 열기 가능 여부 확인
                if (stats.freeOpensUsedToday >= FREE_OPENS_PER_DAY) {
                    return OpenLetterResponse(
                        success = false,
                        method = OpenMethod.FREE,
                        newFreeOpensLeft = FREE_OPENS_PER_DAY - stats.freeOpensUsedToday,
                        newGemBalance = null
                    )
                }
                
                // 무료 열기 사용 기록
                stats.freeOpensUsedToday++
                letterOpeningStatRepository.save(stats)
                
                return OpenLetterResponse(
                    success = true,
                    method = OpenMethod.FREE,
                    newFreeOpensLeft = FREE_OPENS_PER_DAY - stats.freeOpensUsedToday,
                    newGemBalance = null
                )
            }
            
            OpenMethod.GEM -> {
                // 젬 잔액 확인
                val totalIncoming = gemTransactionRepository.getTotalIncoming(user.id) ?: 0
                val totalOutgoing = gemTransactionRepository.getTotalOutgoing(user.id) ?: 0
                val gemBalance = totalIncoming - totalOutgoing
                
                if (gemBalance < GEMS_REQUIRED_PER_OPEN) {
                    return OpenLetterResponse(
                        success = false,
                        method = OpenMethod.GEM,
                        newFreeOpensLeft = null,
                        newGemBalance = gemBalance
                    )
                }
                
                // 젬 사용 기록
                val transaction = GemTransaction(
                    user = user,
                    amount = GEMS_REQUIRED_PER_OPEN,
                    type = GemTransactionType.USAGE
                )
                gemTransactionRepository.save(transaction)
                
                return OpenLetterResponse(
                    success = true,
                    method = OpenMethod.GEM,
                    newFreeOpensLeft = null,
                    newGemBalance = gemBalance - GEMS_REQUIRED_PER_OPEN
                )
            }
            
            OpenMethod.AD -> {
                // 광고 시청 가능 여부 확인
                if (stats.adWatchedToday) {
                    return OpenLetterResponse(
                        success = false,
                        method = OpenMethod.AD,
                        newFreeOpensLeft = null,
                        newGemBalance = null
                    )
                }
                
                // 광고 시청 기록
                stats.adWatchedToday = true
                letterOpeningStatRepository.save(stats)
                
                return OpenLetterResponse(
                    success = true,
                    method = OpenMethod.AD,
                    newFreeOpensLeft = null,
                    newGemBalance = null
                )
            }
        }
    }
} 