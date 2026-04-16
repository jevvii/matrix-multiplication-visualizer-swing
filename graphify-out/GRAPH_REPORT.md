# Graph Report - .  (2026-04-17)

## Corpus Check
- Corpus is ~7,560 words - fits in a single context window. You may not need a graph.

## Summary
- 173 nodes · 335 edges · 8 communities detected
- Extraction: 73% EXTRACTED · 27% INFERRED · 0% AMBIGUOUS · INFERRED: 90 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- [[_COMMUNITY_Page Setup & Context|Page Setup & Context]]
- [[_COMMUNITY_Landing UI Accessors|Landing UI Accessors]]
- [[_COMMUNITY_Tutorial Overlay|Tutorial Overlay]]
- [[_COMMUNITY_Result Rendering|Result Rendering]]
- [[_COMMUNITY_Cell Components|Cell Components]]
- [[_COMMUNITY_Step Playback|Step Playback]]
- [[_COMMUNITY_Theme & Layout|Theme & Layout]]
- [[_COMMUNITY_Audio Feedback|Audio Feedback]]

## God Nodes (most connected - your core abstractions)
1. `TutorialOverlay` - 28 edges
2. `ProcessPage` - 22 edges
3. `MatrixGridPanel` - 16 edges
4. `LandingPage` - 13 edges
5. `FixedGridLayout` - 12 edges
6. `Theme` - 11 edges
7. `RoundCellField` - 10 edges
8. `RoundCellLabel` - 10 edges
9. `MatrixMultiplicationApp` - 10 edges
10. `MatrixContext` - 9 edges

## Surprising Connections (you probably didn't know these)
- None detected - all connections are within the same source files.

## Communities

### Community 0 - "Page Setup & Context"
Cohesion: 0.1
Nodes (4): MatrixContext, BiConsumer, Consumer, MatrixGridPanel

### Community 1 - "Landing UI Accessors"
Cohesion: 0.09
Nodes (2): LandingPage, MatrixMultiplicationApp

### Community 2 - "Tutorial Overlay"
Cohesion: 0.13
Nodes (2): Spot, TutorialOverlay

### Community 3 - "Result Rendering"
Cohesion: 0.13
Nodes (2): ResultPage, Theme

### Community 4 - "Cell Components"
Cohesion: 0.12
Nodes (2): RoundCellField, RoundCellLabel

### Community 5 - "Step Playback"
Cohesion: 0.27
Nodes (2): ProcessPage, Step

### Community 6 - "Theme & Layout"
Cohesion: 0.21
Nodes (1): FixedGridLayout

### Community 7 - "Audio Feedback"
Cohesion: 0.39
Nodes (1): SoundEffects

## Knowledge Gaps
- **1 isolated node(s):** `Step`
  These have ≤1 connection - possible missing edges or undocumented components.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `TutorialOverlay` connect `Tutorial Overlay` to `Landing UI Accessors`?**
  _High betweenness centrality (0.240) - this node is a cross-community bridge._
- **Why does `RoundCellLabel` connect `Cell Components` to `Theme & Layout`?**
  _High betweenness centrality (0.141) - this node is a cross-community bridge._
- **Why does `Theme` connect `Result Rendering` to `Theme & Layout`?**
  _High betweenness centrality (0.134) - this node is a cross-community bridge._
- **What connects `Step` to the rest of the system?**
  _1 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Page Setup & Context` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Should `Landing UI Accessors` be split into smaller, more focused modules?**
  _Cohesion score 0.09 - nodes in this community are weakly interconnected._
- **Should `Tutorial Overlay` be split into smaller, more focused modules?**
  _Cohesion score 0.13 - nodes in this community are weakly interconnected._