:- begin_tests(workshop_quota).
:- use_module(workshop_quota).

test(below_fifty_is_under_quota, true(Workshops == ['Doll Shop'])) :-
    workshops_under_quota([adjustment('Doll Shop', 30)], Workshops).

test(fifty_is_not_under_quota, true(Workshops == [])) :-
    workshops_under_quota([adjustment('Doll Shop', 50)], Workshops).

test(workshops_are_sorted, true(Workshops == ['Doll Shop', 'Kite Shop', 'Train Shop'])) :-
    workshops_under_quota([adjustment('Train Shop', 10),
                           adjustment('Doll Shop', 20),
                           adjustment('Kite Shop', 30)], Workshops).

test(sum_includes_returns, true(Workshops == ['Kite Shop'])) :-
    workshops_under_quota([adjustment('Train Shop', 30),
                           adjustment('Kite Shop', 60),
                           adjustment('Train Shop', 30),
                           adjustment('Kite Shop', -25)], Workshops).

:- end_tests(workshop_quota).
