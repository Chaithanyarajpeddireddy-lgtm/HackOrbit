package com.hackorbit.skills;

import com.hackorbit.common.api.ApiResponse;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillRepository skillRepository;

    public SkillController(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SkillDto>>> listSkills(@RequestParam(required = false) String q) {
        List<SkillEntity> skills = (q == null || q.isBlank())
                ? skillRepository.findAllByOrderByNameAsc()
                : skillRepository.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByNameAsc(q.trim(), q.trim());
        return ResponseEntity.ok(ApiResponse.ok(skills.stream().map(SkillDto::from).toList()));
    }
}
