package com.hackorbit.ai;

import com.hackorbit.ai.AiPayloads.DiscoveredPaperPayload;
import com.hackorbit.ai.AiPayloads.EventResearchPayload;
import com.hackorbit.ai.AiPayloads.GeneratedRoadmapPayload;
import com.hackorbit.ai.AiPayloads.MentorChatResponseDto;
import com.hackorbit.ai.AiPayloads.ProblemAnalysisPayload;
import com.hackorbit.ai.AiPayloads.ProjectLabContext;
import com.hackorbit.ai.AiPayloads.RoadmapInputsDto;
import com.hackorbit.opportunities.model.EventSourceEntity;
import com.hackorbit.opportunities.model.OpportunityEntity;
import com.hackorbit.problems.ProblemStatementEntity;
import java.util.List;
import java.util.UUID;

/**
 * Provider-neutral AI & Research boundary implemented by mock or live (Gemini/Search) adapters.
 */
public interface AiProviderPort {

    String providerKey();

    EventResearchPayload researchOpportunity(
            OpportunityEntity opportunity,
            List<ProblemStatementEntity> problems,
            List<EventSourceEntity> sources
    );

    ProblemAnalysisPayload analyzeProblem(ProblemStatementEntity problem, OpportunityEntity opportunity);

    List<DiscoveredPaperPayload> discoverPapers(ProblemStatementEntity problem);

    GeneratedRoadmapPayload generateRoadmap(
            ProblemStatementEntity problem,
            OpportunityEntity opportunity,
            RoadmapInputsDto inputs
    );

    MentorChatResponseDto chatInProjectLab(ProjectLabContext context, UUID activeTaskId, String userMessage);
}
