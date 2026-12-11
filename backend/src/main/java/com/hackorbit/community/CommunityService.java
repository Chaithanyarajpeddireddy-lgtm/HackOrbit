package com.hackorbit.community;

import com.hackorbit.common.api.ErrorCode;
import com.hackorbit.common.api.PageResponseDto;
import com.hackorbit.common.exception.ApiException;
import com.hackorbit.common.util.JsonSupport;
import com.hackorbit.community.dto.CommunityCommentDto;
import com.hackorbit.community.dto.CommunityPostDetailDto;
import com.hackorbit.community.dto.CommunityPostSummaryDto;
import com.hackorbit.community.dto.CreateCommentRequest;
import com.hackorbit.community.dto.CreatePostRequest;
import com.hackorbit.opportunities.repository.OpportunityRepository;
import com.hackorbit.users.UserEntity;
import com.hackorbit.users.UserRepository;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommunityService {

    private final CommunityPostRepository postRepository;
    private final CommunityCommentRepository commentRepository;
    private final CommunityReactionRepository reactionRepository;
    private final UserRepository userRepository;
    private final OpportunityRepository opportunityRepository;
    private final JsonSupport jsonSupport;

    public CommunityService(
            CommunityPostRepository postRepository,
            CommunityCommentRepository commentRepository,
            CommunityReactionRepository reactionRepository,
            UserRepository userRepository,
            OpportunityRepository opportunityRepository,
            JsonSupport jsonSupport
    ) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.reactionRepository = reactionRepository;
        this.userRepository = userRepository;
        this.opportunityRepository = opportunityRepository;
        this.jsonSupport = jsonSupport;
    }

    @Transactional(readOnly = true)
    public PageResponseDto<CommunityPostSummaryDto> listPosts(String q, UUID opportunityId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50));
        Page<CommunityPostEntity> posts;
        if (opportunityId != null) {
            posts = postRepository.findByOpportunityIdOrderByCreatedAtDesc(opportunityId, pageable);
        } else if (q != null && !q.isBlank()) {
            String query = q.trim();
            posts = postRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrderByCreatedAtDesc(
                    query, query, pageable);
        } else {
            posts = postRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
        return PageResponseDto.from(posts.map(this::toSummary));
    }

    @Transactional(readOnly = true)
    public CommunityPostDetailDto getPost(UUID postId, UUID viewerUserId) {
        CommunityPostEntity post = findPostOrThrow(postId);
        AuthorView author = resolveAuthor(post.getUserId());
        List<CommunityReactionEntity> reactions = reactionRepository.findByPostId(postId);
        Map<ReactionType, Long> counts = countReactions(reactions);
        ReactionType viewerReaction = viewerUserId == null ? null : reactions.stream()
                .filter(r -> r.getUserId().equals(viewerUserId))
                .map(CommunityReactionEntity::getReactionType)
                .findFirst()
                .orElse(null);

        List<CommunityCommentDto> comments = listComments(postId);
        return new CommunityPostDetailDto(
                post.getId(),
                post.getOpportunityId(),
                post.getUserId(),
                author.name(),
                author.avatarUrl(),
                post.getTitle(),
                post.getContent(),
                jsonSupport.readStringList(post.getTagsJson()),
                counts,
                viewerReaction,
                comments,
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }

    @Transactional
    public CommunityPostSummaryDto createPost(UUID userId, CreatePostRequest request) {
        if (request.opportunityId() != null && !opportunityRepository.existsById(request.opportunityId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Opportunity not found");
        }
        CommunityPostEntity saved = postRepository.save(new CommunityPostEntity(
                UUID.randomUUID(),
                userId,
                request.opportunityId(),
                request.title().trim(),
                request.content().trim(),
                request.tags() == null ? "[]" : jsonSupport.writeJson(request.tags())
        ));
        return toSummary(saved);
    }

    @Transactional
    public void deletePost(UUID actorUserId, boolean isAdmin, UUID postId) {
        CommunityPostEntity post = findPostOrThrow(postId);
        if (!isAdmin && !post.getUserId().equals(actorUserId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "Not allowed to delete this post");
        }
        postRepository.delete(post);
    }

    @Transactional(readOnly = true)
    public List<CommunityCommentDto> listComments(UUID postId) {
        findPostOrThrow(postId);
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId).stream()
                .map(this::toCommentDto)
                .toList();
    }

    @Transactional
    public CommunityCommentDto addComment(UUID userId, UUID postId, CreateCommentRequest request) {
        findPostOrThrow(postId);
        CommunityCommentEntity saved = commentRepository.save(new CommunityCommentEntity(
                UUID.randomUUID(),
                postId,
                userId,
                request.content().trim()
        ));
        return toCommentDto(saved);
    }

    @Transactional
    public Map<ReactionType, Long> react(UUID userId, UUID postId, ReactionType reactionType) {
        findPostOrThrow(postId);
        CommunityReactionEntity existing = reactionRepository.findByPostIdAndUserId(postId, userId).orElse(null);
        if (existing != null) {
            existing.setReactionType(reactionType);
            reactionRepository.save(existing);
        } else {
            reactionRepository.save(new CommunityReactionEntity(UUID.randomUUID(), postId, userId, reactionType));
        }
        return countReactions(reactionRepository.findByPostId(postId));
    }

    @Transactional
    public Map<ReactionType, Long> removeReaction(UUID userId, UUID postId) {
        findPostOrThrow(postId);
        reactionRepository.deleteByPostIdAndUserId(postId, userId);
        return countReactions(reactionRepository.findByPostId(postId));
    }

    private CommunityPostEntity findPostOrThrow(UUID postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Post not found"));
    }

    private CommunityPostSummaryDto toSummary(CommunityPostEntity post) {
        AuthorView author = resolveAuthor(post.getUserId());
        List<CommunityReactionEntity> reactions = reactionRepository.findByPostId(post.getId());
        Map<ReactionType, Long> counts = countReactions(reactions);
        long commentCount = commentRepository.countByPostId(post.getId());
        return new CommunityPostSummaryDto(
                post.getId(),
                post.getOpportunityId(),
                post.getUserId(),
                author.name(),
                author.avatarUrl(),
                post.getTitle(),
                post.getContent(),
                jsonSupport.readStringList(post.getTagsJson()),
                commentCount,
                reactions.size(),
                counts,
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }

    private CommunityCommentDto toCommentDto(CommunityCommentEntity comment) {
        AuthorView author = resolveAuthor(comment.getUserId());
        return new CommunityCommentDto(
                comment.getId(),
                comment.getPostId(),
                comment.getUserId(),
                author.name(),
                author.avatarUrl(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }

    private Map<ReactionType, Long> countReactions(List<CommunityReactionEntity> reactions) {
        Map<ReactionType, Long> map = new EnumMap<>(ReactionType.class);
        for (CommunityReactionEntity r : reactions) {
            map.merge(r.getReactionType(), 1L, Long::sum);
        }
        return map;
    }

    private AuthorView resolveAuthor(UUID userId) {
        return userRepository.findById(userId)
                .map(u -> new AuthorView(u.getName(), u.getAvatarUrl()))
                .orElse(new AuthorView("HackOrbit Member", null));
    }

    private record AuthorView(String name, String avatarUrl) {}
}
