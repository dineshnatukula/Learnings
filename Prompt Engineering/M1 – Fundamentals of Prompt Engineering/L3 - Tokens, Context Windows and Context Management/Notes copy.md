===============================================================================================
Lesson 3
Tokens, Context Windows and Context Management
===============================================================================================
This lesson is particularly important if you want to build production-grade AI applications using Java, Spring Boot, Kafka and PostgreSQL.

So far, we have learned:
- Lesson 1: Fundamentals and anatomy of prompts.
- Lesson 2: System, Developer and User instructions.
Now we will understand what happens when prompts and conversation history become large.

The central question: How does an AI application manage the information sent to an LLM without exceeding token limits or wasting money?

Let's learn this from the beginning.
===============================================================================================
1. What is a token?
A token is a unit of text that an LLM processes.

A token can represent:
- A complete word.
- A part of a word.
- A number.
- A punctuation mark.
- A special token used internally to represent message boundaries or other structure.

For example:
Prompt Engineering is interesting.

A tokenizer might split this into:
Original sentence
Prompt Engineering is interesting.
Illustrative tokenization
Prompt
Token 1
 Engineering
Token 2
 is
Token 3
 interesting
Token 4
.
Token 5

Actual token boundaries depend on the model's tokenizer.

Why does tokenization matter?
Suppose you are developing a Contact Management AI application.

A user submits:
Find all contacts whose names start with Rahul.

The LLM receives a tokenized representation of this input, not simply the original sentence as a single unit.

Token count influences:
1. API input cost.
2. API output cost.
3. Context window consumption.
4. Maximum amount of information that can be processed.
5. Processing time.
Important distinction
Tokens are not the same as words.

For rough English-language estimation, one token is often around four characters, or one token per 0.75 words. This is only a rule of thumb, not a reliable tokenizer calculation.
===============================================================================================
2. What is a Context Window?
The context window is the maximum amount of tokenized information a model can process in a single request or interaction context.

It may include:
- System instructions.
- Developer instructions.
- User messages.
- Previous conversation history.
- Retrieved documents.
- Tool results.
- Other supplied information.
Let's use a hypothetical model with a 100,000-token context window.

Context window allocation
100,000 tokens

System instructions
5,000

Developer instructions
10,000

Conversation history
25,000

Retrieved documents
40,000

Current user message
5,000

Total input
85,000 tokens

Remaining theoretical capacity
15,000

Illustrative allocation only. Actual API context limits, message overhead, tool usage and output reservations depend on the model and API configuration.
Notice something?

Even though the user only asked one question, the AI application might send 85,000 tokens because it includes conversation history and retrieved documents.

This can become expensive and inefficient.

Expert principle: More context does not necessarily mean better answers. Relevant context is more important than total context.
===============================================================================================
3. What happens when the context window becomes full?
Let's understand this with a practical example.

Imagine you are building a Contact Management AI Assistant.

A user has a conversation with your application:
User: Create a contact named Rahul.
AI: Contact Rahul created.
User: Update Rahul's phone number.
AI: Phone number updated.
User: What is Rahul's email address?
AI: Rahul's email address is rahul@example.com.
User: Delete Rahul's contact.
AI: Contact deleted.
User: What was Rahul's phone number?

Now imagine the conversation becomes 500 messages long.

If your application sends the entire conversation every time, several problems can occur:
1. Token consumption increases.
2. API costs increase.
3. Request latency may increase.
4. The context window may be exceeded.
5. Old or irrelevant information may distract the model.
What happens when the limit is exceeded?
Depending on the API and application implementation, the request may be rejected, or your application may need to reduce the context before sending it.

The model does not automatically guarantee that it will preserve every important detail from a long conversation.

This brings us to context management.
===============================================================================================
4. Context Management Techniques
There are several techniques used in production AI applications.

Technique 1: Sliding Window
The sliding window technique retains only the most recent N messages.

For example, suppose your conversation contains 100 messages.

Instead of sending all 100, send only the last 10 messages.
Conversation history
Messages 1–90

Older conversation
Excluded

Messages 91–100

Recent conversation
Included

The application retains the latest 10 messages in this simplified example.

Example:
int windowSize = 10;

List<Message> recentMessages =
	messages.subList(
		Math.max(0, messages.size() - windowSize),
		messages.size()
	);


Advantages:
- Simple to implement.
- Reduces token consumption.
- Keeps recent conversation context.
Disadvantages:
- Older important information may be lost.
- The AI might forget earlier requirements.
For example, suppose the user specified Java 17 in message 1, but the application only sends the last 10 messages.

The AI may no longer know that Java 17 is mandatory.

This is why sliding windows alone are insufficient for many production applications.
Technique 2: Conversation Summarization
Instead of retaining all messages, summarize older conversations.

Example:
Original conversation:
User: I want to build a Contact Management System.
User: Use Java 17.
User: Use Spring Boot.
User: Use PostgreSQL.
User: Implement CRUD operations.
User: Add pagination.
User: Use HMAC authentication.
User: Add unit and integration tests.

Summarized context:
Project: Contact Management System.

Technology:
- Java 17
- Spring Boot
- PostgreSQL

Requirements:
- CRUD operations
- Pagination
- HMAC request authentication
- Unit and integration tests


Now the application can send the summary instead of all the original messages.
Summarization flow
100 conversation messages
Original history
Summarization process
Extract decisions, requirements and important facts
5-message equivalent summary
Compact conversation context

Advantages:
- Retains important historical information.
- Reduces token consumption.
- Supports longer conversations.
Disadvantages:
- The summarization model may omit important details.
- Exact values can be lost.
- Summarization itself consumes tokens and may introduce errors.
Expert tip: Never rely on an AI-generated summary as the only storage for critical business information. Keep authoritative data in your database.
Technique 3: Retrieval-Augmented Generation (RAG)
This is one of the most important concepts in AI engineering.

Instead of sending the entire knowledge base to the LLM, retrieve only the information relevant to the current question.
Suppose your Contact Management System has 1 million contacts.
A user asks:
Find Rahul's contact details.
Would you send all one million contacts to the LLM?

Absolutely not.

Instead:
1. Search the database or retrieval system.
2. Find matching records.
3. Retrieve only the authorized records.
4. Supply those records as context to the LLM.
5. Generate the response.

RAG architecture
User question
Find Rahul's contact details.
Retriever
Search relevant records
PostgreSQL / Vector Database
Retrieve authorized matching information
LLM
Generate an answer using retrieved context
Response
Return relevant contact information

Important: For exact contact lookup, ordinary SQL search may be more appropriate than vector search. Vector retrieval is useful for semantic questions such as "Find contacts who work in banking". RAG is an architectural pattern, not necessarily a requirement to use a vector database.
When should you use each technique?
Technique	Best use case
Sliding window	Recent conversational context
Summarization	Retaining important older conversation details
RAG	Retrieving external knowledge or records
Structured memory	Persisting preferences, decisions and project facts
Hybrid approach	Large production AI applications

===============================================================================================
5. Context Engineering – Beyond Prompt Engineering
This is an important advanced concept.

Prompt engineering focuses on designing effective instructions.

Context engineering focuses on selecting, organizing and supplying all the information that an LLM needs to perform a task.

Consider an AI-powered fraud detection system.

You may need to provide:
- System instructions.
- Developer instructions.
- Current transaction details.
- Customer history.
- Device information.
- Previous fraud decisions.
- Relevant rules.
- Model output.
- Conversation history.
The challenge is not simply writing a good prompt.

The challenge is determining:
1. What information is required?
2. Where should the information come from?
3. How much information should be supplied?
4. How should the information be organized?
5. How should irrelevant information be excluded?
6. How should sensitive information be protected?

That is context engineering.

Prompt Engineering vs Context Engineering
Prompt Engineering					Context Engineering
Designs instructions				Designs information flow
Focuses on prompt wording			Focuses on relevant context
Defines expected behaviour			Supplies the data needed
Improves instruction clarity		Improves information relevance
Example: Act as a fraud analyst		Example: Retrieve transaction history and customer features

Expert insight: A well-written prompt with poor context can still produce a poor answer.

===============================================================================================
6. Building a Context Management System using Spring Boot

Now let's connect these concepts to your Full-Stack and AI Engineer learning goals.
Imagine you are building a Contact Management AI Assistant.
You need to maintain conversation history across multiple user requests.

A simple architecture could look like this:
React Application
User sends a message
Spring Boot AI Controller
Context Manager
Token budget · History · Summary · Retrieval
PostgreSQL
Conversation history and metadata
Redis
Recent context and cache
LLM API
Receives optimized context
Response Processing
Save response and update context

6.1 Database design
You could start with three PostgreSQL tables.

Table 1: conversations
Column				Type
id					UUID
user_id				UUID
title				VARCHAR
created_at			TIMESTAMP
updated_at			TIMESTAMP

Table 2: conversation_messages
Column				Type
id					UUID
conversation_id		UUID
role				VARCHAR
content				TEXT
token_count			INTEGER
created_at			TIMESTAMP

Table 3: conversation_summaries
Column				Type
id					UUID
conversation_id		UUID
summary				TEXT
through_message_id	UUID
updated_at			TIMESTAMP

This allows you to store original conversation messages separately from their summaries.

For production, you would also consider message ordering, model/version metadata, tool-call records, retention policies and tenant-level access controls.

6.2 Context manager logic
Your Spring Boot application can follow this sequence:
1. Receive user message.
2. Load conversation metadata.
3. Retrieve recent conversation messages.
4. Load previous conversation summary.
5. Retrieve relevant records if required.
6. Estimate total input tokens.
7. Check available context budget.
8. Remove irrelevant messages or summarize older history.
9. Build the final request.
10. Send request to LLM.
11. Store user message and AI response.
12. Update conversation summary when needed.

This is a simplified application-level workflow.

6.3 Token budget management
Suppose your hypothetical model supports 100,000 tokens.

You decide to allocate:
Component					Budget
System instructions			3,000
Developer instructions		5,000
Conversation summary		5,000
Recent messages				15,000
Retrieved context			20,000
Current user request		2,000
Output reservation			5,000
Safety margin and overhead	5,000
Remaining flexible budget	40,000

The key is to establish an explicit budget instead of allowing conversation history to grow indefinitely.

The token budget should be based on the selected model's actual limits, API configuration and expected output size.

6.4 Example Java implementation
Here is a simplified example of how you might implement context selection.

@Service
public class ConversationContextService {
	private static final int MAX_MESSAGES = 10;
	public List<Message> buildContext(
				List<Message> history) {
		int startIndex = Math.max(0, history.size() - MAX_MESSAGES);
		return history.subList(startIndex, history.size());
	}
}


This implements a basic sliding window.
But remember, this is only a starting point.
A production implementation should use token-aware budgeting rather than simply counting messages.

For example, ten messages might consume 500 tokens, while another ten messages might consume 20,000 tokens.
===============================================================================================
7. Advanced concept – Token Optimization
Now let's understand how to reduce token usage without sacrificing response quality.

Suppose your application sends this developer instruction every time:
You are an extremely experienced and highly skilled
senior software architect who has many years of experience
designing complex enterprise-grade applications...

This is unnecessarily verbose.

A shorter version:
Act as a senior software architect.

Both communicate the core role, but the second is more efficient.

Other optimization techniques:
Technique									Example
Remove redundant instructions				Avoid repeating the same requirement
Use structured data	Send only required 		JSON fields
Limit conversation history					Retain relevant messages
Retrieve selectively						Fetch only relevant documents
Summarize old history						Replace long history with concise summaries
Use smaller output limits					Request only necessary response details

Important: Don't over-optimize
Reducing tokens is not the primary goal.
The goal is to achieve the best possible response quality within reasonable latency and cost.
For example, removing important fraud history just to save tokens could cause the AI to miss a suspicious transaction pattern.
===============================================================================================
8. Practical production scenario
Let's consider a real-world situation from your Kafka and fraud detection background.

Suppose a fraud detection AI service receives 100,000 transaction events per second.
Would you send all 100,000 events individually to an LLM with the entire customer history?
That would be an expensive and potentially slow architecture.

A better architecture might be:
1. Kafka consumes transaction events.
2. Stream processing aggregates transaction features.
3. Redis stores relevant short-lived features.
4. PostgreSQL stores durable transaction and decision records.
5. The fraud service evaluates deterministic rules first.
6. Only selected cases requiring AI analysis are sent to the LLM.
7. The LLM receives a compact, relevant context.
8. The decision is validated and persisted.

This illustrates an important principle:
Context engineering is also about deciding what NOT to send to the LLM.
Not every business operation needs an LLM.
===============================================================================================
9. Knowledge assessment
Let's test your understanding.
Lesson 3 Quiz
0/5 answered

1. What is a token?
A complete sentence
Answer: A unit of text processed by an LLM
A database record
An API request

2. What happens when an application sends excessive conversation history?
AI becomes automatically more accurate
Answer: Token usage and latency may increase
Database size decreases
The context window increases

3. Which technique retains only the latest N messages?
RAG
Summarization
Answer: Sliding Window
Fine-tuning

4. Which technique retrieves relevant information from external knowledge sources?
Answer: RAG
Sliding Window
Tokenization
Fine-tuning

5. Should an AI-generated summary be the authoritative storage for critical business data?
Yes
Answer: No

Score: 5/5
===============================================================================================
10. Assignment 6 – Think like an AI Engineer
Consider this production scenario:
You are developing a Contact Management AI Assistant.
A user has exchanged 1,000 messages with the application.
The application sends the entire conversation history to the LLM for every new request.

As a result:
- API costs are increasing.
- Response latency is increasing.
- The context window is nearly full.
- Some older but important project requirements are getting lost.

Answer these five questions:
1. Which context management techniques would you implement?
2. Would you use sliding windows, summarization or RAG? Why?
3. Where would you store conversation history?
4. How would you preserve important information from older conversations?
5. How would you manage the token budget?

Assignment 6 – Context Engineering

Explain your architecture and reasoning. You can answer in numbered points.

Answer for the Assignemnt...

1. Evaluation of your answers
Question 1: Which context management techniques would you implement?
Your answer: Sliding Window.
Partially correct
Sliding Window is a good starting point, but it is insufficient for a long-running conversation.

Imagine the user has discussed these requirements over 1,000 messages:
- Java 17 must be used.
- Spring Boot is the backend framework.
- PostgreSQL is the source of truth.
- Redis is used for caching.
- HMAC authentication is required.
- API latency must meet specific targets.
If you retain only the last 20 messages, older requirements may disappear from the LLM's context.

What you should implement:
1. Sliding Window – retain relevant recent messages.
2. Summarization – preserve important decisions and older requirements.
3. RAG/retrieval – retrieve relevant historical information when needed.
4. Structured Memory – persist important project requirements, preferences and decisions.
The important point: these techniques complement one another. They are not mutually exclusive.
Question 2: Would you use Sliding Window, Summarization or RAG? Why?
Your answer:
By the time it reaches to some extent, the application might already have implemented partially.

Needs improvement
I understand your possible reasoning: the application might already have implemented some context-management functionality as the conversation grows.

However, the question asks you to explain which techniques you would select and why.

Here is how an architect would distinguish them:
Technique	Purpose	Example
Sliding Window	Keep recent context	Last 20 relevant messages
Summarization	Preserve older important information	Project requirements and decisions
RAG	Retrieve relevant historical information	Find an earlier discussion about HMAC
Structured Memory	Store durable facts	Java 17 is mandatory

My recommendation: Use all four in a hybrid context-management architecture.
Question 3: Where would you store conversation history?
Your answer: PostgreSQL.
Correct
PostgreSQL is a good choice for persistent conversation storage.

You could design these tables:

conversation
Column	Purpose
conversation_id	Conversation identifier
user_id	User identifier
created_at	Creation timestamp

conversation_messages
Column	Purpose
message_id	Message identifier
conversation_id	Conversation reference
role	User / Assistant / Tool
content	Message content
created_at	Message timestamp
token_count	Estimated token count

One improvement: don't store only the latest messages. Preserve the complete conversation history according to your retention policy, even if you send only a small portion to the LLM.

Redis can optionally cache frequently accessed conversation summaries or recent messages, but PostgreSQL remains the persistent store.
Question 4: How would you preserve important information from older conversations?
Your answer: PostgreSQL DB – Summaries table.
Correct, but incomplete
Good choice. However, storing summaries alone is not enough.

Consider this scenario:

The user discussed HMAC authentication 200 messages ago. Later, they ask:

"Can you show me the HMAC implementation we discussed earlier?"

Your summary might contain:

"HMAC authentication is required."

But that summary might not contain the earlier discussion's detailed decisions about:
- HMAC-SHA256
- Request canonicalization
- Timestamp validation
- Nonce-based replay prevention
- Constant-time signature comparison
If those details matter, the application needs to retrieve the original messages or a detailed structured record.

I recommend maintaining:
- Conversation history: Original messages.
- Conversation summaries: Compressed summaries of previous interactions.
- Structured memory: Important requirements, preferences and decisions.
- Retrieval index: Searchable representations of historical content, where semantic retrieval is useful.
One important distinction: PostgreSQL full-text search or SQL queries can retrieve exact information. Vector search is useful when the user asks semantically, rather than using the exact words from the original conversation.
Question 5: How would you manage the token budget?
Your answer:

Your strongest answer: 8.5/10

You proposed:
Component	Token budget
System instructions	3,000
Developer instructions	5,000
Conversation summary	5,000
Recent messages	15,000
Retrieved context	20,000
Current user request	2,000
Output reservation	5,000
Safety margin and overhead	5,000
Remaining flexible budget	40,000
Total	100,000

Your calculation is correct: the allocation adds up to 100,000 tokens.

However, there are three architectural considerations.

Problem 1: Fixed allocation

You have allocated fixed token limits to every component. In a production application, token usage should be dynamic.

For example, a simple question might need only 500 tokens of retrieved context, while a complex architectural question might need 10,000.

Problem 2: Retrieved context

20,000 tokens is a relatively large retrieval allowance. Retrieving more information does not automatically improve answer quality. Irrelevant documents can introduce noise and distract the model.

Use relevance ranking and limit retrieval based on the task.

Problem 3: Remaining flexible budget

40,000 tokens is a large flexible allocation. This is fine as a theoretical reserve, but you should explain how the application distributes it.

Also, a model's context window may include more than the visible text you send, depending on the API and model. You must respect the actual model's context limit and output-token limit.

2. Expert-level architecture
Here is the architecture I would recommend for your Contact Management AI Assistant.
User Request

New message from React frontend


Spring Boot API / Conversation Service

Validate user, conversation and permissions


Context Manager
Sliding Window
Recent messages
Summarizer
Older conversation history
Retriever
Relevant past information
Memory Manager
Durable project facts



Token Budget Manager

Estimate tokens, rank context, remove lower-priority content and reserve output capacity


LLM API

Generate response using selected context


Response Validator and Persistence

Validate response, save conversation and update memory when appropriate


Persistent storage
PostgreSQL
Messages, summaries, structured memory
Search / Vector Index
Historical semantic retrieval


How this architecture works
Let's follow a request.

User asks:

"Show me the HMAC authentication implementation we discussed 200 messages ago."
1. Spring Boot receives the request.
2. Context Manager loads recent messages using a sliding window.
3. Memory Manager retrieves the user's project requirements.
4. Retriever searches historical conversations for HMAC authentication.
5. Summarizer provides the broader project context.
6. Token Budget Manager checks whether everything fits.
7. Relevant information is passed to the LLM.
8. The LLM generates the response.
9. The application saves the new messages and updates summaries or memory when appropriate.
This is much better than sending all 1,000 messages to the LLM on every request.

3. Expert-level token budget design
Your 100,000-token example is a useful starting point. I would change it to a dynamic budget.

Assume a hypothetical model with a 100,000-token context window:
Component	Example allocation
System instructions	2,000
Developer instructions	3,000
Structured memory	2,000
Conversation summary	4,000
Recent messages	10,000
Retrieved context	8,000
Current user request	1,000
Output reservation	5,000
Safety margin / overhead	5,000
Total allocated	40,000
Unused capacity	60,000

These are illustrative allocations, not universal best practices.

Why leave 60,000 tokens unused?

Because there is no requirement to fill the context window. The objective is to provide the model with the most relevant information, not the maximum amount of information.

The application can increase or decrease retrieval and history allocations depending on the request.

For example:
- Simple greeting: minimal context.
- Contact lookup: structured database retrieval.
- Architecture question: project summary plus relevant historical discussions.
- Detailed code continuation: relevant code, technical decisions and recent messages.
Important: Use the model's actual tokenizer or provider token-counting mechanism where available. Character count and word count are not reliable substitutes for precise token budgeting.

===============================================================================================
11. Next lesson
Module 1 – Lesson 4
Zero-Shot, One-Shot and Few-Shot Prompting
We will learn:
- What is zero-shot prompting?
- What is one-shot prompting?
- What is few-shot prompting?
- How examples influence LLM responses.
- How to build reusable prompt templates.
- Practical examples using Java and Spring Boot.
- How to select the right technique for production AI applications.
One thing to remember from today's lesson:

Prompt engineering tells the AI what to do. Context engineering ensures that the AI has the right information to do it.

Both are essential skills for becoming a strong AI Engineer.
===============================================================================================
# Assignment 6 – Context Management Architecture

### 1. Which context management techniques would you implement?

I would implement a hybrid context-management strategy consisting of:

- Sliding Window to retain recent relevant messages.
- Summarization to preserve important information from older conversations.
- RAG to retrieve relevant historical information when required.
- Structured Memory to store durable project requirements, user preferences and technical decisions.

### 2. Would you use Sliding Window, Summarization or RAG? Why?

I would use all three because each solves a different problem.

- Sliding Window provides immediate conversational continuity.
- Summarization compresses older conversations while preserving important information.
- RAG retrieves specific historical information based on the current user request.

For exact structured information, I would prefer PostgreSQL queries. For semantic retrieval, I would use vector search.

### 3. Where would you store conversation history?

I would use PostgreSQL as the persistent storage layer.

I would maintain separate tables for:
- Conversations
- Conversation messages
- Conversation summaries
- Structured memory

Redis could optionally cache frequently accessed recent messages and summaries.

### 4. How would you preserve important information from older conversations?

I would implement a summarization and structured-memory process.

The system would periodically summarize older conversation messages and extract important requirements, decisions and preferences.

I would preserve the original conversation history in PostgreSQL so that detailed information can be retrieved when necessary.

I would maintain metadata such as source, timestamp, priority and validity to prevent outdated information from being treated as current.

### 5. How would you manage the token budget?

I would implement a dynamic token-budget manager based on the model's actual context window.

The manager would:
1. Reserve tokens for system and developer instructions.
2. Allocate tokens for structured memory and conversation summaries.
3. Include relevant recent messages.
4. Retrieve only relevant historical information.
5. Reserve sufficient tokens for the model response.
6. Maintain a safety margin for overhead.
7. Estimate token consumption using the model's tokenizer.
8. Remove or compress lower-priority context when the budget is exceeded.

I would avoid filling the entire context window unnecessarily. The objective is to maximize relevance and minimize token consumption while preserving essential information.
===============================================================================================
6. My assessment
Skill	Assessment
Understanding sliding windows	Good
Database selection	Very good
Summarization	Good
RAG understanding	Needs improvement
Token-budget calculation	Very good
Production architecture	Developing

Final score: 6.5/10

You are thinking in the right direction. Your next step is to move from knowing individual techniques to understanding how they work together in a production system.
Before Lesson 4: One architecture question
Suppose your Contact Management AI Assistant has 10,000 users, and each user has 1,000 conversation messages.

A user asks:

"Show me the database indexing strategy we discussed three months ago."

How would your application retrieve the correct discussion without loading all 1,000 messages into the LLM context?

Explain your approach in 4–6 steps. I want to assess your understanding of retrieval, indexing and context selection before moving to Zero-Shot, One-Shot and Few-Shot Prompting.
===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================

===============================================================================================