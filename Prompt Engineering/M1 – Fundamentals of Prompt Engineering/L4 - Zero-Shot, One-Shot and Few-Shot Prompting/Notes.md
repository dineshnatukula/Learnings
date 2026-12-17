===========================================================================================================
Module 1 – Fundamentals of Prompt Engineering
Lesson 4: Zero-Shot, One-Shot and Few-Shot Prompting
===========================================================================================================
In this lesson, we'll learn how to guide an LLM using examples. This is one of the most important prompt-engineering techniques because it helps control the model's response structure, reasoning approach and consistency.

We'll use your two recurring projects:
1. Contact Management System – Java 17, Spring Boot and PostgreSQL.
2. Fraud Detection System – Kafka, Redis, PostgreSQL and AI-based fraud evaluation.
1. First understand the problem
Imagine you want an LLM to classify customer support requests into categories.

A user submits:
I cannot log in to my account. It says my password is incorrect.

You want the model to return:
{
	"category": "LOGIN_ISSUE",
	"priority": "HIGH"
}


How do you teach the model what output you expect?

There are three common approaches:
- Zero-Shot Prompting
- One-Shot Prompting
- Few-Shot Prompting
Let's understand each.
===========================================================================================================
2. Zero-Shot Prompting
Zero-Shot means asking the model to perform a task without providing examples.

You describe the task and its requirements directly.

Example: Prompt
Act as a customer support classification assistant.

Classify the following customer request into one of these categories:
- LOGIN_ISSUE
- PAYMENT_ISSUE
- ACCOUNT_UPDATE
- TECHNICAL_ISSUE

Assign priority as HIGH, MEDIUM or LOW.
Return JSON only.

Customer request:
"I cannot log in. My password is rejected."

Expected response
{
	"category": "LOGIN_ISSUE",
	"priority": "HIGH"
}
===========================================================================================================
Notice something important: we did not show the LLM any input-output examples.

We simply described:
- Its role
- The task
- The allowed categories
- The expected output format
When should you use Zero-Shot?
- Simple classification.
- Summarization.
- Information extraction.
- General explanations.
- Tasks where the expected behavior is already clear.
Production example – Contact Management

You ask the LLM to identify whether a contact record contains a valid email address.
Validate the following email address.

Email: dinesh@example.com

Return:
VALID or INVALID.

This is zero-shot because no examples are supplied.

One caution: for security-critical or deterministic validation, use application code and established validation libraries rather than relying solely on an LLM.
===========================================================================================================
3. One-Shot Prompting
One-Shot means providing exactly one example of the expected input and output before asking the model to perform the actual task.

Why is this useful?

Sometimes the task is simple, but the expected output convention is not obvious.

Let's consider fraud classification.
One-shot prompt
Prompt
Act as a fraud detection assistant.

Classify transactions as:
LOW_RISK, MEDIUM_RISK or HIGH_RISK.

Example:

Input:
Transaction amount: 100
Country: India
Device: Known device

Output:
{
	"risk": "LOW_RISK"
}

Now classify this transaction:

Transaction amount: 95000
Country: Unknown country
Device: New device

Return JSON only.

Expected response
{
	"risk": "HIGH_RISK"
}

The example demonstrates the expected input-output relationship.

The model can infer the desired classification style from that example.

When should you use One-Shot?
- When the output format is unfamiliar.
- When a task has a specific response convention.
- When one representative example is enough to demonstrate the requirement.
===========================================================================================================
4. Few-Shot Prompting
This is particularly important in production AI systems.

Few-Shot means providing multiple examples to demonstrate the task and the expected behavior.

Let's continue with fraud detection.
Few-shot prompt
Prompt
Act as a fraud detection assistant.

Classify transactions into:
LOW_RISK, MEDIUM_RISK or HIGH_RISK.

Example 1:
Input:
Amount: 100
Device: Known
Location: Usual

Output:
LOW_RISK

Example 2:
Input:
Amount: 5000
Device: Known
Location: Unusual

Output:
MEDIUM_RISK

Example 3:
Input:
Amount: 100000
Device: New
Location: Unusual
VPN: Detected

Output:
HIGH_RISK

Now classify:

Amount: 75000
Device: New
Location: Unusual
VPN: Detected

Return the classification only.

Expected response
HIGH_RISK

Why might this work better than One-Shot?

Because the model sees several examples of how the input characteristics relate to the classification.

It gets a better demonstration of the intended pattern.

However, examples do not guarantee correctness. In a real fraud system, the model should not be the sole authority for blocking transactions. Validated rules and risk models should determine the actual decision.
===========================================================================================================
5. Compare all three techniques
Feature	                Zero-Shot	            One-Shot	    Few-Shot
Examples supplied       0	                    1	            2 or more
Prompt complexity	      Low	                  Medium	      Higher
Token usage	            Lower	                Higher	      Usually highest
Output guidance	Instructions	One example	Multiple examples
Best for	Clear tasks	Demonstrating a pattern	Complex or nuanced patterns

Visual comparison
0
Zero-Shot
Instructions only

1
One-Shot
One example

N
Few-Shot
Multiple examples
===========================================================================================================
6. How Few-Shot Prompting works internally
Let's understand what happens when you provide examples.

Suppose you provide these examples:
Input: "Payment failed"
Output: PAYMENT_ISSUE

Input: "Cannot login"
Output: LOGIN_ISSUE

Input: "Update my phone number"
Output: ACCOUNT_UPDATE

Then you ask:
Input: "My payment was deducted twice"

The model processes the complete prompt as context and generates a response based on the patterns it has learned from its training and the examples you supplied.

This is called in-context learning.

Important distinction:
- The examples do not retrain the model's weights.
- They do not permanently teach the model a new skill.
- They guide the model's behavior for the current inference context.
This is why the same model can perform different tasks depending on the examples in the prompt.
===========================================================================================================
7. Advanced concept: Example selection
Not all examples are equally useful.

Suppose you have 100 historical fraud examples, but your prompt can accommodate only five.

Which five should you select?

A good strategy is to select examples that:
1. Cover different risk categories.
2. Represent normal and unusual scenarios.
3. Include edge cases.
4. Closely resemble the current input.
5. Avoid contradictory or incorrectly labelled examples.
This leads to an advanced technique called Dynamic Few-Shot Prompting.

Instead of hardcoding examples, your application retrieves the most relevant examples for each request.

Production architecture
Incoming user request

Example Retriever
Search historical examples using metadata or semantic similarity

Prompt Builder
Combine instructions, selected examples and current request

LLM
Generate the classification

Output Validator
Validate schema, allowed labels and business rules

For your Spring Boot application, the Example Retriever could use PostgreSQL queries or pgvector similarity search. The Prompt Builder can dynamically insert the selected examples.

This is where Lesson 3 (Context Management and RAG) connects directly to today's lesson.
===========================================================================================================
8. Important production considerations
Few-Shot prompting is powerful, but there are risks.
Problem						Solution
Incorrect examples			Use reviewed, labelled examples
Contradictory examples		Maintain consistent labelling guidelines
Too many examples			Apply relevance selection and token limits
Biased examples				Ensure representative coverage
Outdated examples			Version and periodically refresh examples
Sensitive customer data		Anonymize or exclude personal data

One more important concept: examples should demonstrate the intended behavior, not merely repeat the instructions.

For instance, if you want a JSON response with an explanation field, your examples should demonstrate exactly that structure.
===========================================================================================================
9. Knowledge check – Lesson 4
Let's check your understanding before the assignment.
Lesson 4 Quiz
5/5 answered

1. You ask an LLM to summarize a document without giving any examples. Which technique is this?
Zero-Shot
One-Shot
Few-Shot
Correct
No examples are supplied. The task is described using instructions.

2. You provide one input-output example before asking the LLM to classify a new transaction. Which technique is this?
Zero-Shot
One-Shot
Few-Shot
Correct
Exactly one example is supplied.

3. You provide five labelled fraud examples before asking for a new classification. Which technique is this?
Zero-Shot
One-Shot
Few-Shot
Correct
Multiple examples guide the model's behavior.

4. Do few-shot examples permanently modify the model's weights?
Yes
No
Correct
They provide in-context guidance during inference; they do not retrain the model.

5. Your application has 10,000 historical examples. What is a sensible production strategy?
Send all examples every time
Select relevant examples dynamically
Use random examples every time
Correct
Retrieval and relevance ranking help control token usage and improve example quality.

Your score: 5/5
===========================================================================================================
10. Practical assignment – Assignment 7
Scenario: Contact Management AI Assistant

You are building an AI assistant that classifies user requests into these categories:
- CREATE_CONTACT
- UPDATE_CONTACT
- DELETE_CONTACT
- SEARCH_CONTACT
- GENERAL_QUERY
The assistant sometimes produces inconsistent classifications.

For example:
- "Find Dinesh's phone number" → SEARCH_CONTACT
- "Change Dinesh's phone number" → UPDATE_CONTACT
- "Remove Dinesh from my contacts" → DELETE_CONTACT
Your task:
1. Write a Zero-Shot prompt for this classification task.
2. Improve it using One-Shot prompting.
3. Improve it further using Few-Shot prompting with at least four examples.
4. Explain why your Few-Shot prompt should produce more consistent classifications.
5. Explain how you would dynamically select examples in a production Spring Boot application.
Important: Use structured JSON output for all three prompts. Make sure the model cannot invent categories outside the five permitted categories.

I will evaluate your three prompts, technical reasoning, example quality and production architecture out of 10.

After this lesson, we'll move to Module 1, Lesson 5 – Prompt Templates, Variables and Dynamic Prompt Construction, where we will start building reusable prompts in Java 17 and Spring Boot.
===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================

===========================================================================================================