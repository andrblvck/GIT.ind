# Comparison of XML parsing approaches (DOM, SAX, XPath)

This document satisfies Part II §5 of the assignment: comparison of XML parsers by memory, speed, complexity, use cases, and trade-offs.

## 1. Memory usage

| Approach | Memory profile |
|----------|----------------|
| **DOM** | Loads the entire document into an in-memory tree. Memory grows with file size; large XML files can cause high heap use. |
| **SAX** | Event-driven, constant memory for typical handlers; does not store the whole tree. Suitable for very large streams. |
| **XPath (with DOM)** | Same as DOM for loading: the document is fully materialized before XPath runs. XPath adds small overhead for compiled expressions and result sets. |

## 2. Speed (observational)

On small student files (as in this lab), all three complete in milliseconds; differences are negligible without profiling. In general:

- **SAX** tends to be fastest for **sequential, single-pass** reading because it does not build a tree.
- **DOM** pays the cost of tree construction up front; random access to nodes is then cheap.
- **XPath** evaluation on top of DOM adds expression resolution cost; for repeated queries on the same loaded document, compiled XPath can still be efficient.

## 3. Complexity

| Approach | API complexity |
|----------|----------------|
| **DOM** | Moderate: navigate trees, lists of children, casting to `Element`. Verbose but familiar. |
| **SAX** | Higher for beginners: state machine in `DefaultHandler`, manual tracking of current element and text. |
| **XPath** | Low for queries once the document exists: expressive selectors; requires understanding of XPath 1.0 syntax and often DOM anyway. |

## 4. Use cases

- **DOM**: Config files, medium-size documents, when you need to traverse or modify the tree, or integrate with XPath.
- **SAX**: High-volume ingestion, logging pipelines, very large XML where memory is constrained.
- **XPath**: Reporting, filtering (`//student[number(grade) > 85]`), when the task is “query-shaped” rather than “scan-shaped.”

## 5. Advantages and disadvantages

**DOM**

- *Advantages:* Random access; easy to reuse nodes; works well with XPath and XSLT; mutable tree if needed.
- *Disadvantages:* High memory on big inputs; full parse required before any logic runs.

**SAX**

- *Advantages:* Streaming, low memory; fast for read-only sequential processing.
- *Disadvantages:* No random access; awkward for deep structural edits; handler code can become hard to maintain.

**XPath (on DOM)**

- *Advantages:* Clear, declarative queries; less boilerplate for filters and projections.
- *Disadvantages:* Depends on a loaded model (typically DOM); XPath 1.0 typing/number quirks need care in predicates.

---

*Conclusion:* For small educational XML (this project), **DOM + XPath** is often the most readable. For production **large-file** ingestion, **SAX** (or **StAX**, a pull-parser variant) is usually preferred unless the workflow truly requires a full in-memory tree.
