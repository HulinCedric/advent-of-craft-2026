#!/bin/bash
################################################################################
################################################################################
#####                                                                      #####
#####   DO NOT TOUCH THIS FILE.     DO NOT EDIT IT.     DO NOT "FIX" IT.   #####
#####                                                                      #####
#####   IT IS NOT THE PROBLEM.  IT IS THE JUDGE.                           #####
#####   (you were told. the README told you. this header tells you.)       #####
#####                                                                      #####
#####   Written in a hurry by Alberon's team. Black box: it only calls     #####
#####   ./ration.sh and compares what comes out. It explains nothing.      #####
#####                                                                      #####
################################################################################
################################################################################
./build.sh || { echo "BUILD FAILED"; exit 2; }

OKC=0
KOC=0

t() {
  nm="$1"; ex="$2"; shift; shift
  out=$(./ration.sh "$@" 2>/dev/null | head -1)
  if [ "$ex" == "ERROR" ]; then
    case "$out" in ERROR*) r=1;; *) r=0;; esac
  else
    if [ "$out" == "$ex" ]; then r=1; else r=0; fi
  fi
  if [ $r -eq 1 ]; then
    OKC=$((OKC+1)); echo "  ok      $nm   input: $*"
  else
    KOC=$((KOC+1)); echo "  FAILED  $nm   input: $*   expected: $ex   actual: ${out:-<nothing>}"
  fi
}

t S01 3.0   Pip     1800
t S02 4.5   Nutmeg  1800
t S03 2.0   Tinsel  1800
t S04 3.0   Jingle  1800
t S05 3.0   Pip     600
t S06 1.5   Pip     300
t S07 2.2   Nutmeg  300
t S08 1.5   Pip     60
t S09 1.5   Pip     0
t S10 1.5   Tinsel  300
t S11 3.0   Ember   100
t S12 4.5   Cinder  100
t S13 3.7   Holly   250
t S14 2.9   Sprig   299
t S15 2.0   Clove   200
t S16 ERROR Pip     -5
t S17 ERROR Grinch  1000

echo
echo "$OKC passed, $KOC FAILED"
[ $KOC -eq 0 ]
