:- begin_tests(workshop_quota).
:- use_module(workshop_quota).

test(below_fifty_is_under_quota, true(Workshops == ['Doll Shop'])) :-
    workshops_under_quota([adjustment('Doll Shop', 30)], Workshops).

test(fifty_is_not_under_quota, true(Workshops == [])) :-
    workshops_under_quota([adjustment('Doll Shop', 50)], Workshops).

% TODO: scenario - workshops under quota come out sorted by name:
% Train Shop 10, Doll Shop 20, Kite Shop 30 -> Doll Shop, Kite Shop, Train Shop
% TODO: scenario - adjustments of the same workshop are added up, returns included:
% Train Shop 30, Kite Shop 60, Train Shop 30, Kite Shop -25 -> Kite Shop

:- end_tests(workshop_quota).
