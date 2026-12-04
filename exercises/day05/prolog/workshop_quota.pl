:- module(workshop_quota, [workshops_under_quota/2]).

workshops_under_quota(Adjustments, Workshops) :-
    findall(Workshop,
            ( member(adjustment(Workshop, Units), Adjustments),
              Units < 50
            ),
            Workshops).
