import 'package:flutter/material.dart';
import 'package:flutter_hooks/flutter_hooks.dart';
import 'package:hooks_riverpod/hooks_riverpod.dart';
import 'package:dearglobe/providers/letter_provider.dart';
import 'package:dearglobe/models/letter.dart';
import 'package:dearglobe/ui/widgets/tag_selection.dart';
import 'package:dearglobe/ui/theme/app_theme.dart';
import 'package:dearglobe/ui/widgets/loading_overlay.dart';

class ComposeLetterScreen extends HookConsumerWidget {
  const ComposeLetterScreen({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final letterState = ref.watch(letterProvider);
    final titleController = useTextEditingController();
    final contentController = useTextEditingController();
    final formKey = useState(GlobalKey<FormState>());
    final selectedTags = useState<Set<String>>({});
    final isLoading = useState(false);
    
    final screenHeight = MediaQuery.of(context).size.height;
    final theme = Theme.of(context);

    return Scaffold(
      appBar: AppBar(
        title: Text('새 편지 작성', style: theme.textTheme.titleLarge),
        elevation: 0,
        backgroundColor: theme.colorScheme.background,
        foregroundColor: theme.colorScheme.onBackground,
        centerTitle: true,
        actions: [
          TextButton(
            onPressed: isLoading.value 
              ? null 
              : () async {
                  if (formKey.value.currentState!.validate() && selectedTags.value.isNotEmpty) {
                    isLoading.value = true;
                    try {
                      await ref.read(letterProvider.notifier).createLetter(
                        title: titleController.text,
                        content: contentController.text,
                        tags: selectedTags.value,
                      );
                      Navigator.pop(context);
                    } catch (e) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(content: Text('편지 저장 중 오류가 발생했습니다: $e')),
                      );
                    } finally {
                      isLoading.value = false;
                    }
                  } else if (selectedTags.value.isEmpty) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      const SnackBar(content: Text('태그를 하나 이상 선택해주세요')),
                    );
                  }
                },
            child: Text(
              '완료',
              style: TextStyle(
                color: theme.colorScheme.primary,
                fontWeight: FontWeight.bold,
                fontSize: 16,
              ),
            ),
          ),
        ],
      ),
      body: LoadingOverlay(
        isLoading: isLoading.value,
        child: GestureDetector(
          onTap: () => FocusScope.of(context).unfocus(),
          child: Form(
            key: formKey.value,
            child: ListView(
              padding: const EdgeInsets.all(20.0),
              children: [
                // 제목 입력
                TextFormField(
                  controller: titleController,
                  decoration: InputDecoration(
                    hintText: '제목을 입력하세요',
                    hintStyle: theme.textTheme.titleMedium?.copyWith(
                      color: theme.colorScheme.onBackground.withOpacity(0.5)
                    ),
                    border: InputBorder.none,
                    contentPadding: const EdgeInsets.symmetric(vertical: 16.0),
                  ),
                  style: theme.textTheme.titleLarge,
                  maxLength: 100,
                  textInputAction: TextInputAction.next,
                  validator: (value) => 
                    value == null || value.isEmpty ? '제목을 입력해주세요' : null,
                ),
                
                const Divider(height: 1),
                
                // 태그 선택
                Container(
                  margin: const EdgeInsets.symmetric(vertical: 16.0),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        '태그 선택',
                        style: theme.textTheme.titleSmall?.copyWith(
                          fontWeight: FontWeight.bold
                        ),
                      ),
                      const SizedBox(height: 8),
                      TagSelectionWidget(
                        selectedTags: selectedTags.value,
                        onTagsChanged: (newTags) {
                          selectedTags.value = newTags;
                        },
                        maxTags: 10,
                      ),
                    ],
                  ),
                ),
                
                const Divider(height: 1),
                
                // 내용 입력 
                Container(
                  constraints: BoxConstraints(
                    minHeight: screenHeight * 0.5, // 화면 높이의 50%
                  ),
                  child: TextFormField(
                    controller: contentController,
                    decoration: InputDecoration(
                      hintText: '편지 내용을 작성해주세요...',
                      hintStyle: theme.textTheme.bodyLarge?.copyWith(
                        color: theme.colorScheme.onBackground.withOpacity(0.5)
                      ),
                      border: InputBorder.none,
                      contentPadding: const EdgeInsets.symmetric(vertical: 16.0),
                    ),
                    style: theme.textTheme.bodyLarge,
                    maxLines: null,
                    minLines: 15,
                    maxLength: 5000,
                    textInputAction: TextInputAction.newline,
                    keyboardType: TextInputType.multiline,
                    validator: (value) => 
                      value == null || value.isEmpty ? '내용을 입력해주세요' : null,
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
} 