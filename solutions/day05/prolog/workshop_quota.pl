:- module(workshop_quota, [workshops_under_quota/2]).

workshops_under_quota(Adjustments, Workshops) :-
    findall(Workshop, under_quota(Adjustments, Workshop), Unsorted),
    sort(Unsorted, Workshops).

under_quota(Adjustments, Workshop) :-
    bagof(Units, member(adjustment(Workshop, Units), Adjustments), Entries),
    sum_list(Entries, Total),
    Total < 50.
