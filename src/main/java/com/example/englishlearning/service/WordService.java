package com.example.englishlearning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.englishlearning.entity.Word;
import com.example.englishlearning.mapper.WordMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class WordService {

    private final WordMapper wordMapper;

    public WordService(WordMapper wordMapper) {
        this.wordMapper = wordMapper;
    }

    public List<Word> listWordbook(Long userId) {
        return wordMapper.selectWordbook(userId);
    }

    /** 收藏表达，同一用户同一句子下同一表达不重复收藏 */
    public String addWord(Long userId, Long sentenceId, String word, String phonetic, String meaning) {
        if (word == null || word.isBlank()) {
            return "内容不能为空";
        }
        LambdaQueryWrapper<Word> wrapper = new LambdaQueryWrapper<Word>()
                .eq(Word::getUserId, userId)
                .eq(Word::getSentenceId, sentenceId)
                .eq(Word::getWord, word.trim());
        if (wordMapper.selectCount(wrapper) > 0) {
            return "已经收藏过啦";
        }
        Word item = new Word();
        item.setUserId(userId);
        item.setSentenceId(sentenceId);
        item.setWord(word.trim());
        item.setPhonetic(phonetic == null ? "" : phonetic.trim());
        item.setMeaning(meaning == null ? "" : meaning.trim());
        item.setCreateTime(LocalDateTime.now());
        wordMapper.insert(item);
        return null;
    }

    public void deleteById(Long id, Long userId) {
        wordMapper.delete(new LambdaQueryWrapper<Word>()
                .eq(Word::getId, id)
                .eq(Word::getUserId, userId));
    }
}
