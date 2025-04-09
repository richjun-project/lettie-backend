import 'package:flutter/material.dart';
import 'package:hooks_riverpod/hooks_riverpod.dart';

final availableTagsProvider = Provider<List<String>>((ref) {
  // 서버에서 가져오는 태그 목록으로 대체할 수 있습니다
  return [
    '여행', '음악', '영화', '독서', '요리', 
    '스포츠', '게임', '예술', '패션', '기술',
    '건강', '교육', '사진', '자연', '동물',
    '철학', '역사', '과학', '문화', '언어',
    '음식', '취미', '인간관계', '일상', '직장'
  ];
});

class TagSelectionWidget extends ConsumerWidget {
  final Set<String> selectedTags;
  final Function(Set<String>) onTagsChanged;
  final int maxTags;

  const TagSelectionWidget({
    Key? key,
    required this.selectedTags,
    required this.onTagsChanged,
    this.maxTags = 10,
  }) : super(key: key);

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final availableTags = ref.watch(availableTagsProvider);
    final theme = Theme.of(context);
    
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        // 선택된 태그 표시
        if (selectedTags.isNotEmpty) ...[
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: selectedTags.map((tag) {
              return Chip(
                label: Text(
                  tag,
                  style: TextStyle(
                    color: theme.colorScheme.onPrimary,
                    fontWeight: FontWeight.w500,
                  ),
                ),
                backgroundColor: theme.colorScheme.primary,
                deleteIconColor: theme.colorScheme.onPrimary,
                onDeleted: () {
                  final newTags = Set<String>.from(selectedTags);
                  newTags.remove(tag);
                  onTagsChanged(newTags);
                },
              );
            }).toList(),
          ),
          const SizedBox(height: 16),
        ],

        // 태그 개수 표시
        Padding(
          padding: const EdgeInsets.only(bottom: 8.0),
          child: Text(
            '태그 선택 (${selectedTags.length}/$maxTags)',
            style: TextStyle(
              fontSize: 14,
              color: theme.colorScheme.onBackground.withOpacity(0.6),
            ),
          ),
        ),
        
        // 태그 선택 영역
        if (selectedTags.length < maxTags)
          Container(
            decoration: BoxDecoration(
              color: theme.colorScheme.surface,
              borderRadius: BorderRadius.circular(8),
              border: Border.all(
                color: theme.colorScheme.outline.withOpacity(0.2),
              ),
            ),
            padding: const EdgeInsets.all(12),
            child: Wrap(
              spacing: 8,
              runSpacing: 8,
              children: availableTags
                  .where((tag) => !selectedTags.contains(tag))
                  .map((tag) {
                return ChoiceChip(
                  label: Text(tag),
                  selected: false,
                  backgroundColor: theme.colorScheme.surface,
                  side: BorderSide(
                    color: theme.colorScheme.outline.withOpacity(0.3),
                  ),
                  onSelected: (_) {
                    if (selectedTags.length < maxTags) {
                      final newTags = Set<String>.from(selectedTags);
                      newTags.add(tag);
                      onTagsChanged(newTags);
                    }
                  },
                );
              }).toList(),
            ),
          )
        else
          Padding(
            padding: const EdgeInsets.symmetric(vertical: 8.0),
            child: Text(
              '최대 태그 개수에 도달했습니다.',
              style: TextStyle(
                fontSize: 14,
                color: theme.colorScheme.error,
              ),
            ),
          ),
      ],
    );
  }
} 