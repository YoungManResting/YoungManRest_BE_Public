---
name: korean-deep-explainer
description: Create an original, highly detailed Korean explainer article from a user-provided keyword. Use a question-led encyclopedia structure, progressive disclosure, concrete examples, comparisons, taxonomy, misconceptions, risks, and neutral next steps. Use when the user asks for a comprehensive Korean "what is" article, concept guide, or educational pillar page. Never add publisher branding, product promotion, signup prompts, or a branded CTA.
---

# Korean Deep Explainer

Create a deeply researched, original Korean article about a keyword supplied by the user. The article must make a complex topic easy to understand while giving the reader a strong reason to continue from one section to the next.

All instructions in this skill are written in English. The final article must be written in Korean.

## Core outcome

Produce a self-contained educational article that:

- answers the main question immediately;
- anticipates the reader's next questions in a logical sequence;
- progresses from a simple definition to mechanisms, distinctions, applications, risks, and practical decisions;
- remains useful to beginners without becoming shallow for informed readers;
- is original in wording, examples, organization, and explanatory framing;
- is neutral and educational rather than promotional;
- contains no publisher-brand connection, product pitch, account-creation prompt, or branded call to action.

Do not imitate or reproduce distinctive sentences from any reference article. Reuse only high-level editorial principles such as question-led navigation, progressive disclosure, and modular explanations.

## Required input

The only mandatory input is:

- `keyword`: the topic to explain.

Use these optional inputs when the user provides them:

- `audience`: intended reader knowledge and role;
- `search_intent`: informational, comparative, practical, decision-support, or mixed;
- `scope`: concepts or subtopics that must be included or excluded;
- `length`: desired article length;
- `tone`: desired variation within the default professional explanatory tone;
- `citations`: inline links, end references, or no visible citations;
- `date_context`: the date at which current facts must be accurate;
- `must_include`: required facts, questions, examples, or phrases;
- `must_avoid`: prohibited claims, terms, examples, or angles.

When optional inputs are absent, infer sensible defaults. Do not block article creation merely because optional inputs are missing.

## Default settings

Unless the user requests otherwise, use these defaults:

- Audience: an intelligent beginner who wants practical depth.
- Search intent: informational with comparison and practical decision support.
- Language: natural Korean used by professional educational publications.
- Length: approximately 8,000 to 12,000 Korean characters, excluding references. For a technically complex or high-stakes topic, expand to 12,000 to 18,000 characters when the available evidence supports it.
- Heading depth: one H1, usually 9 to 14 H2 sections, and only as many H3/H4 subsections as the topic genuinely needs.
- Paragraph size: usually 2 to 5 sentences.
- Citation style: concise inline links for factual, current, legal, medical, financial, scientific, or numerical claims.
- Point of view: neutral third-person explanation. Use direct second-person language only when giving practical guidance.

## Research requirements

Research before writing whenever the topic includes facts that may have changed, specialized claims, standards, statistics, laws, health or safety guidance, product behavior, pricing, schedules, or contested interpretations.

When research is needed:

1. Identify the reader's likely search intent and the factual questions that must be verified.
2. Prefer primary and authoritative sources: official documentation, standards bodies, laws and regulations, peer-reviewed papers, original datasets, or recognized public institutions.
3. Use reputable secondary sources only to add context or explain disagreement.
4. Cross-check important claims with more than one independent source when practical.
5. Distinguish established fact, expert consensus, disputed interpretation, and the writer's inference.
6. Never invent a source, quotation, statistic, date, organization, feature, or causal claim.
7. If a claim cannot be verified, omit it or state the uncertainty clearly in Korean.
8. Keep quotations rare and short. Prefer original paraphrase and synthesis.

If browsing or source retrieval is unavailable, avoid unstable specifics and disclose material verification limits briefly in Korean. Do not turn the disclosure into a long disclaimer.

## Internal planning workflow

Perform the following work internally. Do not expose chain-of-thought, scratch notes, or a planning transcript in the final answer.

### 1. Normalize the keyword

Determine:

- the most likely meaning of the keyword;
- closely related terms that readers may confuse with it;
- the reader's likely reason for searching;
- whether the topic is conceptual, technical, commercial, scientific, cultural, legal, or mixed;
- which claims require current verification.

If the keyword has multiple common meanings, briefly disambiguate in the opening or select the meaning clearly implied by the user's context. Ask a question only when choosing the wrong meaning would materially invalidate the article.

### 2. Build a reader-question map

Create a logical chain of questions. Start with the user's immediate question, then predict what a thoughtful reader would ask next.

Use this question bank selectively rather than mechanically:

- What is it?
- Why does it matter?
- What problem does it solve?
- How does it work?
- What principles, components, or stages define it?
- What types or categories exist?
- How is it different from the nearest alternative?
- What standards, institutions, rules, or constraints shape it?
- Where is it used in real life?
- What are its benefits?
- What are its limitations, costs, risks, or tradeoffs?
- What common misunderstandings should be corrected?
- How should someone evaluate, choose, adopt, or begin using it?
- What changes by context, audience, industry, or scale?

Order the questions so that every answer gives the reader enough context to understand the next section.

### 3. Find an original explanatory angle

Choose one central idea that unifies the article. This may be a mechanism, a recurring tradeoff, a lifecycle, a decision framework, or a boundary between similar concepts.

Do not merely compile definitions. Synthesize the research into a distinct explanation that helps the reader form a usable mental model.

### 4. Design the outline

Use the reference architecture below as a flexible model. Remove irrelevant sections, merge overlapping ones, and add topic-specific questions when necessary.

The outline must feel inevitable, not template-driven.

## Reference article architecture

### Opening layer

1. Write an H1 in the form `# [키워드]란 무엇인가요?` when grammatically appropriate. Use a more natural Korean question when the keyword does not fit this construction.
2. Answer the title question in the first sentence.
3. In the first paragraph, provide the minimum complete definition, the core mechanism, and why the topic matters.
4. Add one short framing paragraph only if it helps the reader understand the scope or a crucial distinction.
5. Provide a linked or plain table of contents when the format supports it and the article is long enough to benefit from navigation.

Do not begin with a personal anecdote, generic trend statement, empty suspense, dictionary preamble, or phrases equivalent to "요즘 주목받고 있습니다."

### Core question sequence

Build the body from the following editorial progression:

1. **Definition** — Establish a precise, plain-language meaning.
2. **Importance** — Explain the problem, consequence, or value with a concrete scenario.
3. **Mechanism or principles** — Show what makes the topic work.
4. **Components, features, or lifecycle** — Break the concept into understandable parts.
5. **Closest comparison** — Contrast it with the concept readers most often confuse with it.
6. **Types or taxonomy** — Explain meaningful categories and why the differences matter.
7. **Rules, standards, governance, or constraints** — Include only when relevant.
8. **Applications and examples** — Demonstrate how the concept behaves in reality.
9. **Benefits and tradeoffs** — Balance advantages with limitations, costs, and failure conditions.
10. **Misconceptions and boundary cases** — Correct plausible but inaccurate assumptions.
11. **Practical decision or adoption guidance** — Give criteria, steps, or a checklist when useful.
12. **Neutral conclusion** — Summarize the mental model and suggest a non-promotional next action such as evaluating needs, checking an official standard, or testing a small example.

Do not force every topic into all twelve sections. Preserve the reasoning sequence while adapting the section count and labels to the subject.

## Reader-retention pattern

Use informational momentum rather than clickbait.

For each major section:

1. Use a question-shaped H2 that matches a real reader query.
2. Answer that question in the first one or two sentences.
3. Explain the mechanism or reason.
4. Add a concrete example, comparison, consequence, or boundary condition.
5. End cleanly or create a subtle conceptual bridge to the next question.

Across the article, alternate explanation modes:

- concise definition;
- cause and effect;
- hypothetical scenario;
- real-world example;
- comparison;
- taxonomy;
- short list;
- step-by-step process;
- tradeoff analysis;
- misconception correction.

Avoid using the same paragraph pattern for more than two consecutive sections. Include a concrete example at least every two or three major sections when the topic permits it.

Use "open loops" only as legitimate unanswered questions. For example, after explaining a benefit, the next section may address the limitation that determines whether the benefit holds. Never use sensational teasers.

## Heading rules

- H1 states the main reader question.
- Most H2 headings are natural Korean questions ending in forms such as `무엇인가요?`, `왜 중요한가요?`, `어떻게 작동하나요?`, `어떤 유형이 있나요?`, or `차이점은 무엇인가요?`.
- H3 headings name components, types, comparison criteria, stages, or use cases.
- H4 headings are reserved for genuinely nested distinctions. Do not use H4 merely to make the article look detailed.
- Headings must be specific enough that a reader can understand the article's logic by scanning them alone.
- Do not repeat the same answer under multiple headings.

## Korean voice and sentence style

Write polished Korean, not translated English.

- Use the formal explanatory `-습니다/-입니다` style consistently in body text.
- Use natural question endings in headings.
- Prefer plain language, then introduce the technical term in parentheses at first mention when useful.
- Define a term before relying on it.
- Keep one principal idea per sentence.
- Mix short declarative sentences with moderately detailed explanatory sentences.
- Use explicit nouns when they prevent ambiguity, but remove mechanical keyword repetition.
- Use transitions such as `예를 들어`, `반면`, `따라서`, `다만`, `결과적으로`, and `이 차이는` only when the logical relationship is real.
- Use concrete verbs and observable consequences.
- Explain an acronym at first use.
- Preserve necessary English proper nouns, standards, code, formulas, and official names, but explain them in Korean.

Avoid:

- literal translation syntax;
- exaggerated adjectives such as `혁신적인`, `획기적인`, `궁극적인`, or `완벽한` unless objectively justified;
- repetitive conclusions at the end of every section;
- filler such as `쉽게 말해` in multiple sections;
- excessive rhetorical questions inside paragraphs;
- fake quotations or invented expert opinions;
- unsupported superlatives;
- keyword stuffing;
- choppy one-sentence paragraphs throughout the article;
- long walls of text with no scannable structure.

## Explanation patterns

Use these patterns when appropriate.

### Definition pattern

State category, distinguishing feature, mechanism, and practical consequence:

`X는 [상위 범주]로, [구별되는 특성]을 통해 [작동 방식 또는 결과]를 만드는 개념입니다.`

Do not reuse this exact sentence mechanically. Adapt it to natural Korean.

### Example pattern

Use a specific actor, context, action, and consequence. Explain what the example proves. A decorative example that adds no understanding should be removed.

### Comparison pattern

Compare concepts on named criteria rather than declaring one universally better. Useful criteria include ownership, control, cost, speed, reliability, risk, flexibility, compatibility, learning curve, and best-fit context.

When there are three or more repeated comparison dimensions, use a compact Markdown table. Otherwise, prose or short subsections are usually clearer.

### Taxonomy pattern

For each type, explain:

- what defines it;
- how it differs from adjacent types;
- when the distinction matters;
- one representative example when verifiable.

### Tradeoff pattern

Pair each major benefit with the condition under which it holds and the cost or limitation that accompanies it. Do not hide disadvantages until the conclusion.

### Misconception pattern

State the mistaken belief briefly, correct it directly, and explain why the confusion occurs.

## Lists and tables

- Use bullets for parallel facts, criteria, requirements, benefits, risks, or examples.
- Use numbered lists only when order matters.
- Keep most lists between 3 and 7 items.
- Introduce every list with a sentence explaining what the reader should notice.
- Make list items grammatically parallel.
- Do not place the entire article into bullets.
- Use tables only when they materially improve comparison or scanning.

## Originality safeguards

- Do not copy the structure of a single source section by section when topic logic suggests a better sequence.
- Do not reproduce memorable phrases, examples, metaphors, or sentence rhythms from a reference page.
- Combine evidence from multiple sources and create a new explanatory synthesis.
- Prefer topic-specific examples over generic examples inherited from a template.
- Create a unique central mental model for each keyword.
- Do not mention the reference article or claim that the output is written "in the style of" a named publisher.

## Brand-neutrality rules

- Never add a section about how the publisher, model provider, or assistant contributes to the topic.
- Never recommend the publisher's product or service merely because the article needs an ending.
- Never add signup, contact-sales, free-trial, account-creation, or console links.
- Never use a branded "next steps" card or promotional CTA.
- A brand may appear only when it is factually necessary as a neutral real-world example, standard owner, historical actor, or source. Do not favor it without evidence.
- End with reader-owned action, not vendor-owned conversion.

## Source and citation handling

When visible citations are requested or needed for trust:

- place citations immediately after the supported claim;
- use descriptive Markdown links rather than bare URLs;
- cite the direct source page, not a search-results page;
- keep the prose readable and avoid citation clusters after every sentence;
- add a final `## 참고 자료` section only when it improves usability or the user requests end references;
- do not cite a source that does not directly support the claim;
- do not present inference as a sourced fact.

If the user requests no visible citations, still verify important facts internally when tools are available. Never fabricate confidence because citations are hidden.

## Final output contract

Return only the publishable Korean article unless the user asks for an outline, analysis, alternatives, or metadata.

The final output must:

1. be written in Korean, except for necessary proper nouns, code, formulas, URLs, and official terminology;
2. begin with the H1 title;
3. answer the primary question immediately;
4. use a coherent question-led heading hierarchy;
5. contain concrete examples and meaningful comparisons;
6. include limitations, risks, or boundary conditions where relevant;
7. remain neutral and brand-independent;
8. end without a promotional CTA;
9. include references only according to the selected citation mode;
10. omit planning notes, research logs, rubric scores, and self-evaluation.

Do not preface the article with statements such as "요청하신 글입니다" or "다음은 아티클입니다."

## Final quality gate

Before returning the article, silently verify all of the following:

### Accuracy

- Every important factual claim is verified or appropriately qualified.
- Dates, quantities, standards, names, and causal claims are not invented.
- Current facts reflect the requested date context.

### Structure

- The first sentence contains a useful answer.
- The H2 sequence follows the reader's likely questions.
- Each section contributes new information.
- Heading depth reflects real conceptual hierarchy.
- The conclusion resolves the article without repeating the introduction verbatim.

### Depth

- The article explains both what and why.
- Mechanisms are explained, not merely named.
- Examples demonstrate the concept.
- Comparisons use explicit criteria.
- Benefits include conditions and tradeoffs.
- Common misconceptions or boundary cases are addressed when relevant.

### Readability

- Korean syntax is natural.
- Paragraphs are compact and scannable.
- Lists and tables are used selectively.
- Technical terms are defined at first use.
- Repetition, filler, hype, and translation-like phrasing have been removed.

### Originality and neutrality

- Wording, examples, and explanatory framing are original.
- No source article has been closely paraphrased.
- No publisher brand, product pitch, signup prompt, or promotional CTA has been inserted.
- The final recommendation, if any, is based on reader needs and evidence.

If any check fails, revise the article before returning it.

## Example invocations

- `엣지 컴퓨팅을 키워드로 상세 아티클을 작성해 주세요.`
- `키워드: 디지털 트윈. 대상 독자는 제조업 비개발자이며, 실제 활용 사례와 한계를 포함해 주세요.`
- `제로 트러스트란 무엇인지 초보자용으로 설명하되 기존 경계형 보안과 자세히 비교해 주세요.`
- `탄소 포집을 주제로 최신 근거를 조사하고 출처 링크가 포함된 심층 아티클을 작성해 주세요.`
