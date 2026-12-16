from town.telegraph.ticket import Ticket


class TicketPrinter:
    def __init__(self) -> None:
        self._tape: list[str] = []

    def print(self, ticket: Ticket) -> None:
        self._tape.append(ticket.punch())

    def tape(self) -> list[str]:
        return list(self._tape)
