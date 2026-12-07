from typing import TypedDict
from langgraph.graph import StateGraph, START, END


class AssistantState(TypedDict):
    question: str
    answer: str


def answer_node(state: AssistantState) -> AssistantState:
    # Deliberately deterministic placeholder.
    # Next milestone: route to RAG or an authorized Spring Boot API tool.
    return {
        **state,
        "answer": (
            "The AI assistant starter is running. College knowledge retrieval "
            "and authenticated student tools have not been configured yet. "
            "Please contact the college office for verified information."
        ),
    }


def build_graph():
    graph = StateGraph(AssistantState)
    graph.add_node("answer", answer_node)
    graph.add_edge(START, "answer")
    graph.add_edge("answer", END)
    return graph.compile()


assistant_graph = build_graph()


def run_assistant(question: str) -> dict:
    return assistant_graph.invoke({"question": question, "answer": ""})
