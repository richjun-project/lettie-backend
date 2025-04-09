import 'dart:convert';
import 'package:http/http.dart' as http;
import 'package:hooks_riverpod/hooks_riverpod.dart';
import 'package:dearglobe/models/letter.dart';
import 'package:dearglobe/services/auth_service.dart';
import 'package:dearglobe/config/app_config.dart';

class ApiService {
  final String baseUrl;
  final AuthService authService;

  ApiService({required this.baseUrl, required this.authService});

  Future<List<Letter>> getLetters() async {
    final token = await authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    final response = await http.get(
      Uri.parse('$baseUrl/api/v1/letters'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final List<dynamic> jsonData = json.decode(response.body);
      return jsonData.map((data) => Letter.fromJson(data)).toList();
    } else {
      throw Exception('편지 목록을 불러오는데 실패했습니다.');
    }
  }

  Future<List<Letter>> getLettersByFilter({
    String? country,
    String? gender,
    String? sortBy,
  }) async {
    final token = await authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    final queryParams = <String, String>{};
    if (country != null) queryParams['country'] = country;
    if (gender != null) queryParams['gender'] = gender;
    if (sortBy != null) queryParams['sortBy'] = sortBy;

    final uri = Uri.parse('$baseUrl/api/v1/letters').replace(
      queryParameters: queryParams,
    );

    final response = await http.get(
      uri,
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final List<dynamic> jsonData = json.decode(response.body);
      return jsonData.map((data) => Letter.fromJson(data)).toList();
    } else {
      throw Exception('편지 목록을 불러오는데 실패했습니다.');
    }
  }

  Future<List<Letter>> getMyLetters() async {
    final token = await authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    final response = await http.get(
      Uri.parse('$baseUrl/api/v1/letters/my'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final List<dynamic> jsonData = json.decode(response.body);
      return jsonData.map((data) => Letter.fromJson(data)).toList();
    } else {
      throw Exception('내 편지 목록을 불러오는데 실패했습니다.');
    }
  }

  Future<Letter> getLetter(int id) async {
    final token = await authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    final response = await http.get(
      Uri.parse('$baseUrl/api/v1/letters/$id'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      return Letter.fromJson(json.decode(response.body));
    } else {
      throw Exception('편지를 불러오는데 실패했습니다.');
    }
  }

  Future<Letter> createLetter({
    required String title,
    required String content,
    required Set<String> tags,
  }) async {
    final token = await authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    final response = await http.post(
      Uri.parse('$baseUrl/api/v1/letters'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: json.encode({
        'title': title,
        'content': content,
        'tags': tags.toList(),
      }),
    );

    if (response.statusCode == 201) {
      return Letter.fromJson(json.decode(response.body));
    } else {
      throw Exception('편지 작성에 실패했습니다.');
    }
  }

  Future<Letter> updateLetter({
    required int id,
    required String title,
    required String content,
    required Set<String> tags,
  }) async {
    final token = await authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    final response = await http.put(
      Uri.parse('$baseUrl/api/v1/letters/$id'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: json.encode({
        'title': title,
        'content': content,
        'tags': tags.toList(),
      }),
    );

    if (response.statusCode == 200) {
      return Letter.fromJson(json.decode(response.body));
    } else {
      throw Exception('편지 수정에 실패했습니다.');
    }
  }

  Future<void> deleteLetter(int id) async {
    final token = await authService.getAccessToken();
    if (token == null) {
      throw Exception('인증 정보가 없습니다.');
    }

    final response = await http.delete(
      Uri.parse('$baseUrl/api/v1/letters/$id'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode != 204) {
      throw Exception('편지 삭제에 실패했습니다.');
    }
  }
}

final apiServiceProvider = Provider<ApiService>((ref) {
  final authService = ref.watch(authServiceProvider);
  final config = ref.watch(appConfigProvider);
  return ApiService(baseUrl: config.apiBaseUrl, authService: authService);
}); 