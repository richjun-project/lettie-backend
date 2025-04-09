import 'package:flutter/material.dart';
import 'package:hooks_riverpod/hooks_riverpod.dart';
import 'package:dearglobe/models/letter.dart';
import 'package:dearglobe/services/api_service.dart';
import 'package:dearglobe/services/auth_service.dart';

class LetterNotifier extends StateNotifier<AsyncValue<List<Letter>>> {
  final ApiService _apiService;
  final AuthService _authService;

  LetterNotifier(this._apiService, this._authService) : super(const AsyncValue.loading()) {
    fetchLetters();
  }

  Future<void> fetchLetters() async {
    try {
      state = const AsyncValue.loading();
      final letters = await _apiService.getLetters();
      state = AsyncValue.data(letters);
    } catch (e, stackTrace) {
      state = AsyncValue.error(e, stackTrace);
    }
  }

  Future<void> fetchLettersByFilter({
    String? country,
    String? gender,
    String sortBy = 'latest',
  }) async {
    try {
      state = const AsyncValue.loading();
      final letters = await _apiService.getLettersByFilter(
        country: country,
        gender: gender,
        sortBy: sortBy,
      );
      state = AsyncValue.data(letters);
    } catch (e, stackTrace) {
      state = AsyncValue.error(e, stackTrace);
    }
  }

  Future<void> fetchMyLetters() async {
    try {
      state = const AsyncValue.loading();
      final letters = await _apiService.getMyLetters();
      state = AsyncValue.data(letters);
    } catch (e, stackTrace) {
      state = AsyncValue.error(e, stackTrace);
    }
  }

  Future<Letter> createLetter({
    required String title,
    required String content,
    required Set<String> tags,
  }) async {
    final token = await _authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    final letter = await _apiService.createLetter(
      title: title,
      content: content,
      tags: tags,
    );

    state.whenData((letters) {
      state = AsyncValue.data([letter, ...letters]);
    });

    return letter;
  }

  Future<Letter> updateLetter({
    required int id,
    required String title,
    required String content,
    required Set<String> tags,
  }) async {
    final token = await _authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    final updatedLetter = await _apiService.updateLetter(
      id: id,
      title: title,
      content: content,
      tags: tags,
    );

    state.whenData((letters) {
      final updatedLetters = letters.map((letter) {
        return letter.id == id ? updatedLetter : letter;
      }).toList();
      state = AsyncValue.data(updatedLetters);
    });

    return updatedLetter;
  }

  Future<void> deleteLetter(int id) async {
    final token = await _authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    await _apiService.deleteLetter(id);

    state.whenData((letters) {
      final updatedLetters = letters.where((letter) => letter.id != id).toList();
      state = AsyncValue.data(updatedLetters);
    });
  }
}

final letterProvider = StateNotifierProvider<LetterNotifier, AsyncValue<List<Letter>>>((ref) {
  final apiService = ref.watch(apiServiceProvider);
  final authService = ref.watch(authServiceProvider);
  return LetterNotifier(apiService, authService);
});

final selectedLetterProvider = StateProvider<Letter?>((ref) => null); 