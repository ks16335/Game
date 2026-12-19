# High-Level Design Guide: Small Tools, Enhancements, and Enterprise Modules

## 1. Approach by Context

* **Small Tool:** Keep boundaries tight and overhead minimal. Focus on the input/output contract, core state or pipeline stages, invalid input handling, and clear exit or failure behavior.
* **Existing Software Enhancement:** Map the delta rather than rewriting the whole system. Identify existing modules touched, backward-compatibility constraints, data/state migration or schema changes, and what stays untouched.
* **Enterprise Software Module:** Anchor on integration points and non-functional constraints. Define the module boundary, upstream/downstream contracts, shared state or data ownership, failure isolation, and operational limits (latency, throughput, auth, auditability).

---

## 2. Core Pointers

* **Do homework first:** Read existing code, configs, docs, and data models before asking questions so interviews target real ambiguities.
* **Run targeted interviews:** Talk to users, product/business owners, maintainers, and downstream consumers to uncover unwritten rules, edge cases, and non-goals.
* **Define scope and boundary early:** State **In Scope**, **Out of Scope**, and where the work sits inside the larger system before drawing detailed flows.
* **Separate roles, state, and invariants:** Name core entities and responsibilities, list state held, and state rules/invariants that must always hold across transitions.
* **Trace bounded flows and edge cases:** Walk through happy paths, invalid inputs, partial failures, and boundary conditions within the defined component boundary.

---

## 3. Don'ts

* **Do not drop into LLD or code:** Avoid class diagrams, method signatures, return types, database DDL, or implementation snippets during HLD.
* **Do not diagram the entire enterprise:** Keep interaction flows scoped to the defined boundary and its direct neighbors.
* **Do not over-engineer small tools:** Skip heavy enterprise patterns (distributed event buses, multi-region failovers, elaborate layered abstractions) unless a concrete requirement demands them.
* **Do not silently alter existing contracts:** In enhancements or modules, avoid breaking existing APIs, schemas, or side effects without explicit agreement.
* **Do not leave state transitions implicit:** Specify what changes, what stays unchanged, and when a flow terminates or rejects invalid input.


## 4. HLD for Tools

* Purpose, In Scope, Out of Scope, Constraints
* Flow ( business process in simpler terms )
* Architecture - Usually Layered Design - UI | App , if needed Storage
* Core Domain and its Entity, Capabilities
* NFR ( if needed )
* Key Decisions ( if needed )
