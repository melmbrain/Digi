"""DigimonService.evolution(short number) (jadx output) -> Kotlin evolution table + human-readable table

Usage:
  python -I extract_evolution.py <DigimonService.java> <species.json> <EvolutionTable.kt output> <evolution_table.md output>

Approach
  1. Tokenize the evolution() body and parse it into if/else/block/return/call statements.
  2. The original is a long run of `if (N == number) {...}` blocks, so for each species number N that appears,
     partially evaluate with number=N (folding number comparisons to constants) to build that species' own decision tree.
     return / evolution2 / rookieEvo etc. are treated as terminating. It is an error if code would still run after termination.
  3. Short-circuit evaluation order (&&, ||) is preserved (advanceEvo/ultEvo have side effects).
  4. Emit the tree as Kotlin constructor calls (EvoNode) and as a Markdown table.

Species names: uses `nameJa` from species.json when present, otherwise `name`.
"""
import json
import re
import sys

# ── Tokenizing ─────────────────────────────────────────────

TOKEN_RE = re.compile(r'''
    (?P<ws>\s+)
  | (?P<num>\d+L?)
  | (?P<id>[A-Za-z_][A-Za-z_0-9]*(?:\.[A-Za-z_][A-Za-z_0-9]*)*)
  | (?P<op>==|!=|<=|>=|&&|\|\||[-+<>!(){};,=.])
''', re.X)


def extract_method(src, signature):
    start = src.index(signature)
    i = src.index('{', start)
    depth = 0
    for j in range(i, len(src)):
        if src[j] == '{':
            depth += 1
        elif src[j] == '}':
            depth -= 1
            if depth == 0:
                return src[i + 1:j], src.count('\n', 0, i) + 1
    raise ValueError('could not find end of method')


def tokenize(body, first_line):
    # strip casts, pastEvo.get((byte) N).shortValue() -> PAST_N
    toks = []
    line = first_line
    pos = 0
    while pos < len(body):
        m = TOKEN_RE.match(body, pos)
        if not m:
            raise ValueError(f'tokenize failed {line}: {body[pos:pos + 40]!r}')
        text = m.group(0)
        if m.lastgroup != 'ws':
            toks.append((m.lastgroup, text, line))
        line += text.count('\n')
        pos = m.end()
    # post-process: strip (short)/(byte)/(int)/(long) casts
    out = []
    i = 0
    while i < len(toks):
        if (toks[i][1] == '(' and i + 2 < len(toks) and toks[i + 1][1] in ('short', 'byte', 'int', 'long')
                and toks[i + 2][1] == ')'):
            i += 3
            continue
        out.append(toks[i])
        i += 1
    # pastEvo.get ( N ) .shortValue ( ) -> PAST N
    res = []
    i = 0
    while i < len(out):
        t = out[i]
        if t[1] == 'pastEvo.get':
            seq = [x[1] for x in out[i:i + 7]]
            assert seq[1] == '(' and seq[3] == ')' and seq[4] == '.' and seq[5] == 'shortValue' \
                and seq[6] == '(' and out[i + 7][1] == ')', seq
            res.append(('past', int(seq[2]), t[2]))
            i += 8
            continue
        res.append(t)
        i += 1
    return res


# ── Parsing ──────────────────────────────────────────

class Parser:
    def __init__(self, toks):
        self.t = toks
        self.i = 0

    def peek(self, k=0):
        return self.t[self.i + k][1] if self.i + k < len(self.t) else None

    def line(self):
        return self.t[self.i][2]

    def eat(self, v=None):
        tok = self.t[self.i]
        if v is not None and tok[1] != v:
            raise ValueError(f'line {tok[2]}: expected {v!r}, got {tok[1]!r}')
        self.i += 1
        return tok

    def stmts_until(self, end):
        out = []
        while self.peek() != end:
            out.append(self.stmt())
        return out

    def stmt(self):
        p = self.peek()
        ln = self.line()
        if p == '{':
            self.eat('{')
            body = self.stmts_until('}')
            self.eat('}')
            return ('block', body)
        if p == 'if':
            self.eat('if')
            self.eat('(')
            c = self.expr()
            self.eat(')')
            then = self.stmt()
            els = None
            if self.peek() == 'else':
                self.eat('else')
                els = self.stmt()
            return ('if', c, then, els, ln)
        if p == 'return':
            self.eat('return')
            self.eat(';')
            return ('return', ln)
        if p == 'while':
            # wait loop at entry (while (enter) {...}) — irrelevant to the decision
            self.eat('while')
            depth = 0
            while True:
                v = self.eat()[1]
                if v == '{':
                    depth += 1
                elif v == '}':
                    depth -= 1
                    if depth == 0:
                        break
            return ('skip', ln)
        # plain statement: raw text up to ;
        parts = []
        while self.peek() != ';':
            tok = self.eat()
            parts.append(str(tok[1]) if tok[0] != 'past' else f'PAST{tok[1]}')
        self.eat(';')
        return ('call', ' '.join(parts), ln)

    # expressions: or > and > not > comparison > primary
    def expr(self):
        a = self.and_()
        while self.peek() == '||':
            self.eat()
            a = ('or', a, self.and_())
        return a

    def and_(self):
        a = self.unary()
        while self.peek() == '&&':
            self.eat()
            a = ('and', a, self.unary())
        return a

    def unary(self):
        if self.peek() == '!':
            self.eat()
            return ('not', self.unary())
        return self.cmp()

    def cmp(self):
        a = self.prim()
        if self.peek() in ('==', '!=', '<', '>', '<=', '>='):
            op = self.eat()[1]
            b = self.prim()
            return ('cmp', op, a, b)
        return a

    def prim(self):
        tok = self.t[self.i]
        if tok[1] == '(':
            self.eat('(')
            e = self.expr()
            self.eat(')')
            return e
        if tok[0] == 'num':
            self.eat()
            return ('lit', int(tok[1].rstrip('L')))
        if tok[0] == 'past':
            self.eat()
            return ('past', tok[1])
        if tok[1] in ('advanceEvo', 'ultEvo'):
            self.eat()
            self.eat('(')
            self.eat(')')
            return ('fn', tok[1])
        if tok[1] in ('number', 'D_tranningCount', 'D_penalty'):
            self.eat()
            return ('var', tok[1])
        raise ValueError(f'line {tok[2]}: unknown expression {tok[1]!r}')


# ── Partial evaluation ──────────────────────────────────────────

CALL_RE = re.compile(r'^(evolution2|rookieEvo|champEvo|perfectEvo|ultiEvo|setDigimon) \( ([\d ,]+) \)$')
# init statements following setDigimon in the egg-hatch block (handled by the engine's hatch logic)
HATCH_SIDE = [
    'M_life.SetValue ( 1 + lifeTemp )',
    'D_maxMotion = HttpConstants.f92SP',
    'process_stage = 0',
    'D_hungryCount = 0',
    'D_strengthCount = callCycle',
    'D_penalty = 0',
    'D_deathCount = 0',
    'D_penaltySleep = ( D_penaltySleep - 1 )',
    'minGiga = M_giga.GetValue ( )',
    'M_dp.SetValue ( M_MaxDP.GetValue ( ) )',
    'D_drool = false',
    'D_alarmHungry2 = false',
    'D_alarmStrength2 = false',
    'lifeTemp = 0L',
]

STAY = ('stay',)


class Unsupported(Exception):
    pass


def fold(e, n):
    """Fold the expression with number=n. Result: True/False or the residual expression"""
    k = e[0]
    if k == 'cmp':
        op, a, b = e[1], e[2], e[3]
        if ('var', 'number') in (a, b):
            other = b if a == ('var', 'number') else a
            assert other[0] == 'lit', e
            eq = other[1] == n
            if op == '==':
                return eq
            if op == '!=':
                return not eq
            raise Unsupported(f'{op} comparison against number')
        # normalize
        if a[0] == 'lit' and b[0] == 'past' and op in ('==', '!='):
            c = ('past', b[1], a[1])
            return c if op == '==' else ('not', c)
        if a[0] == 'lit' and b == ('var', 'D_tranningCount') and op == '<':
            return ('trainGt', a[1])
        if a[0] == 'lit' and b == ('var', 'D_penalty') and op == '>':
            return ('penaltyLt', a[1])
        raise Unsupported(f'comparison {e}')
    if k == 'fn':
        return ('advance',) if e[1] == 'advanceEvo' else ('ultEvo',)
    if k == 'not':
        a = fold(e[1], n)
        if isinstance(a, bool):
            return not a
        return a[1] if a[0] == 'not' else ('not', a)
    if k in ('and', 'or'):
        a = fold(e[1], n)
        if isinstance(a, bool):
            if k == 'and':
                return fold(e[2], n) if a else False
            return True if a else fold(e[2], n)
        b = fold(e[2], n)
        if isinstance(b, bool):
            # a has side effects and must not be dropped, so only a constant b is simplified away
            if (k == 'and' and b) or (k == 'or' and not b):
                return a
            raise Unsupported(f'{k} with constant right side: {e}')
        # !a || !b  ->  !(a && b)  (same evaluation order)
        if k == 'or' and a[0] == 'not' and b[0] == 'not':
            return ('not', ('and', a[1], b[1]))
        return (k, a, b)
    raise Unsupported(f'expression {e}')


class Ctx:
    def __init__(self, n):
        self.n = n
        self.lines = set()   # original line numbers used in this species' decision
        self.warnings = []


def run(stmts, cont, ctx):
    """Result tree of executing a statement list + continuation (cont). Stops at a terminating node."""
    if not stmts:
        if not cont:
            return STAY
        return run(cont[0], cont[1:], ctx)
    s, rest = stmts[0], stmts[1:]
    k = s[0]
    if k == 'skip':
        return run(rest, cont, ctx)
    if k == 'block':
        return run(s[1], [rest] + cont, ctx)
    if k == 'return':
        ctx.lines.add(s[1])
        return STAY
    if k == 'if':
        c = fold(s[1], ctx.n)
        then = [s[2]]
        els = [s[3]] if s[3] is not None else []
        if c is True:
            ctx.lines.add(s[4])
            return run(then, [rest] + cont, ctx)
        if c is False:
            return run(els, [rest] + cont, ctx)
        ctx.lines.add(s[4])
        t = run(then, [rest] + cont, ctx)
        f = run(els, [rest] + cont, ctx)
        if c[0] == 'not':
            c, t, f = c[1], f, t
        if t == f and not has_effect(c):
            return t
        return ('if', c, t, f)
    if k == 'call':
        text = s[1]
        m = CALL_RE.match(text)
        if not m:
            raise Unsupported(f'line {s[2]}: unknown statement {text!r}')
        ctx.lines.add(s[2])
        fn = m.group(1)
        args = tuple(int(x) for x in m.group(2).split(','))
        if fn == 'setDigimon':
            # egg hatch: following init statements are only verified
            side = []
            i = 0
            while i < len(rest) and rest[i][0] == 'call':
                side.append(rest[i][1])
                i += 1
            if side != HATCH_SIDE or i >= len(rest) or rest[i][0] != 'return':
                raise Unsupported(f'line {s[2]}: unexpected hatch block {side}')
            return ('hatch', args[0])
        node = {'evolution2': 'go', 'rookieEvo': 'rookie', 'champEvo': 'champ',
                'perfectEvo': 'perfect', 'ultiEvo': 'ulti'}[fn]
        # verify that code remaining after termination really does nothing
        after = run(rest, cont, ctx)
        if after != STAY:
            raise Unsupported(f'line {s[2]}: code would still run after evolution call {after}')
        return (node,) + args
    raise Unsupported(f'statement {s}')


def has_effect(c):
    if c[0] in ('advance', 'ultEvo'):
        return True
    if c[0] in ('and', 'or'):
        return has_effect(c[1]) or has_effect(c[2])
    if c[0] == 'not':
        return has_effect(c[1])
    return False


def species_numbers(stmts, out):
    for s in stmts:
        if s[0] == 'block':
            species_numbers(s[1], out)
        elif s[0] == 'if':
            collect_number_lits(s[1], out)
            species_numbers([s[2]], out)
            if s[3] is not None:
                species_numbers([s[3]], out)


def collect_number_lits(e, out):
    if e[0] == 'cmp':
        if ('var', 'number') in (e[2], e[3]):
            other = e[3] if e[2] == ('var', 'number') else e[2]
            out.append(other[1])
    elif e[0] in ('and', 'or'):
        collect_number_lits(e[1], out)
        collect_number_lits(e[2], out)
    elif e[0] == 'not':
        collect_number_lits(e[1], out)


# ── Output: Kotlin ───────────────────────────────────────

def kt_cond(c):
    k = c[0]
    if k == 'past':
        return f'Past({c[1]}, {c[2]})'
    if k == 'trainGt':
        return f'TrainGt({c[1]})'
    if k == 'penaltyLt':
        return f'PenaltyLt({c[1]})'
    if k == 'advance':
        return 'Advance'
    if k == 'ultEvo':
        return 'UltEvo'
    if k == 'not':
        return f'Not({kt_cond(c[1])})'
    if k == 'and':
        return f'And({kt_cond(c[1])}, {kt_cond(c[2])})'
    if k == 'or':
        return f'Or({kt_cond(c[1])}, {kt_cond(c[2])})'
    raise ValueError(c)


def kt_node(t, ind):
    k = t[0]
    if k == 'stay':
        return 'Stay'
    if k == 'go':
        return f'Go({t[1]})'
    if k == 'hatch':
        return f'Hatch({t[1]})'
    if k in ('rookie', 'champ', 'perfect', 'ulti'):
        return f'{k.capitalize()}({", ".join(map(str, t[1:]))})'
    if k == 'if':
        pad = '    ' * (ind + 1)
        return (f'If(\n{pad}{kt_cond(t[1])},\n{pad}{kt_node(t[2], ind + 1)},\n{pad}{kt_node(t[3], ind + 1)},\n'
                + '    ' * ind + ')')
    raise ValueError(t)


# ── Output: Markdown ─────────────────────────────────────

def md_cond(c, nm):
    k = c[0]
    if k == 'past':
        return f'pastEvo[{c[1]}]={nm(c[2])}'
    if k == 'trainGt':
        return f'training>{c[1]}'
    if k == 'penaltyLt':
        return f'care mistakes<{c[1]}'
    if k == 'advance':
        return 'advanceEvo'
    if k == 'ultEvo':
        return 'ultEvo(battles≥100, mistakes≤1)'
    if k == 'not':
        return f'NOT({md_cond(c[1], nm)})'
    if k == 'and':
        return f'{md_cond(c[1], nm)} AND {md_cond(c[2], nm)}'
    if k == 'or':
        return f'({md_cond(c[1], nm)} OR {md_cond(c[2], nm)})'
    raise ValueError(c)


def md_rows(t, conds, nm, rows):
    k = t[0]
    if k == 'if' and t[1][0] == 'and':
        # for display: (a AND b) ? T : F  ==  a ? (b ? T : F) : F  (same evaluation order)
        md_rows(('if', t[1][1], ('if', t[1][2], t[2], t[3]), t[3]), conds, nm, rows)
        return
    if k == 'if':
        c = t[1]
        md_rows(t[2], conds + [md_cond(c, nm)], nm, rows)
        if c[0] == 'advance':
            if t[3] == STAY:
                return  # advanceEvo failed -> no evolution (explained in table header; row omitted)
            neg = ['advanceEvo failed/unavailable']
        elif c[0] == 'past':
            # pastEvo comparisons chained as else-if are mutually exclusive, so don't stack NOTs
            nxt = t[3]
            first = None
            if nxt[0] == 'if':
                first = nxt[1][1] if nxt[1][0] == 'and' else nxt[1]
            if first is not None and first[0] == 'past' and first[1] == c[1]:
                neg = []
            else:
                neg = [f'pastEvo[{c[1]}]=other']
        else:
            neg = [f'NOT {md_cond(c, nm)}']
        # an earlier 'pastEvo[k]=other' means the same once a new comparison for that stage appears, so leave it
        md_rows(t[3], conds + neg, nm, rows)
        return
    pre = ' AND '.join(conds)
    def add(cond, to):
        full = ' AND '.join(x for x in (pre, cond) if x)
        rows.append((full or '(always)', to))
    if k == 'stay':
        add('', None)
    elif k in ('go', 'hatch'):
        add('hatch' if k == 'hatch' else '', t[1])
    elif k == 'rookie':
        add('lucemon flag', 233)
        add('impmon flag', 194)
        add('care mistakes 0-2', t[1])
        add('care mistakes 3-5', t[2])
        add('care mistakes 6+', t[3])
    elif k == 'champ':
        add('training≥25, mistakes≤3', t[1])
        add('training≥25, mistakes≥4', t[2])
        add('training≤24, mistakes≤3', t[3])
        add('training≤24, mistakes≥4', t[4])
    elif k == 'perfect':
        add('battles≥40, mistakes≤3', t[1])
        add('battles≥40, mistakes≥4', t[2])
        add('battles≤39, mistakes≤3', t[3])
        add('battles≤39, mistakes≥4', t[4])
    elif k == 'ulti':
        add('battles≥80, mistakes≤2', t[1])
        add('battles≥80, mistakes≥3', t[2])
        add('battles≤79, mistakes≤2', t[3])
        add('battles≤79, mistakes≥3', t[4])


def targets(t, out):
    k = t[0]
    if k == 'if':
        targets(t[2], out)
        targets(t[3], out)
    elif k in ('go', 'hatch'):
        out.append(t[1])
    elif k in ('rookie', 'champ', 'perfect', 'ulti'):
        out.extend(t[1:])
        if k == 'rookie':
            out.extend([233, 194])


def resolve(t, past):
    """For chart comparison: the leaf reached given pastEvo, assuming advanceEvo/ultEvo succeed"""
    while t[0] == 'if':
        t = t[2] if assume(t[1], past) else t[3]
    return t


def assume(c, past):
    k = c[0]
    if k == 'past':
        return past.get(c[1]) == c[2]
    if k in ('advance', 'ultEvo'):
        return True
    if k == 'not':
        return not assume(c[1], past)
    if k == 'and':
        return assume(c[1], past) and assume(c[2], past)
    if k == 'or':
        return assume(c[1], past) or assume(c[2], past)
    if k in ('trainGt', 'penaltyLt'):
        return True
    raise ValueError(c)


def chart_check(table, stage, nm):
    """The fan chart draws each Rookie as 3 rows: [Champion A-D / Ultimate A-D / Mega A-D].
    I.e. it assumes the 4 Champions from the same Rookie all share the same perfectEvo args (Ultimate A-D),
    and those Ultimates all share the same ultiEvo args. Find Rookies where the code differs from this."""
    out = []
    for r in sorted(table):
        if stage.get(r) != 3:
            continue
        root = resolve(table[r], {0: None})
        if root[0] != 'champ':
            # branches on egg number (Agumon 77) — use egg 24
            root = resolve(table[r], {0: 24})
            if root[0] != 'champ':
                continue
        perf = {}
        for ch in root[1:]:
            perf[ch] = resolve(table[ch], {3: r, 4: ch}) if ch in table else ('none',)
        line = f'- {nm(r)}: Champions ' + ', '.join(nm(x) for x in root[1:])
        if len(set(perf.values())) != 1:
            out.append(line + ' — **Ultimate args differ per Champion**: ' + '; '.join(
                f'{nm(ch)}→{fmt_node(v, nm)}' for ch, v in perf.items()))
            continue
        only = next(iter(perf.values()))
        if only[0] != 'perfect':
            out.append(line + f' — Ultimate node is not perfectEvo: {fmt_node(only, nm)}')
            continue
        ult = {}
        for ch in root[1:]:
            for u in only[1:]:
                ult[(ch, u)] = resolve(table[u], {3: r, 4: ch}) if u in table else ('none',)
        good = {v for v in ult.values() if v[0] == 'ulti'}
        stuck = [k for k, v in ult.items() if v[0] != 'ulti']
        if len(good) > 1:
            out.append(line + f' / Ultimates {fmt_node(only, nm)} — **Mega args differ per path**: ' + '; '.join(
                f'{nm(ch)}→{nm(u)}→{fmt_node(v, nm)}' for (ch, u), v in ult.items()))
        elif stuck:
            out.append(line + f' / Megas {fmt_node(next(iter(good)), nm) if good else "-"} — '
                       '**dead-end paths (no further evolution in original)**: '
                       + '; '.join(f'{nm(ch)}→{nm(u)}' for ch, u in stuck))
    return out


def fmt_node(t, nm):
    if t[0] in ('rookie', 'champ', 'perfect', 'ulti'):
        return f'{t[0]}(' + ', '.join(nm(x) for x in t[1:]) + ')'
    if t[0] == 'go':
        return f'go({nm(t[1])})'
    return t[0]


def main(java_path, species_path, kt_out, md_out):
    src = open(java_path, encoding='utf-8').read()
    body, first_line = extract_method(src, 'public void evolution(short number)')
    toks = tokenize(body, first_line)
    p = Parser(toks)
    stmts = []
    while p.i < len(p.t):
        stmts.append(p.stmt())

    nums = []
    species_numbers(stmts, nums)
    order = list(dict.fromkeys(nums))
    dup = [n for n in order if nums.count(n) > 1]

    species = json.load(open(species_path, encoding='utf-8'))['species']
    stage = {s['number']: s['stage'] for s in species}
    name = {s['number']: (s.get('nameJa') or s['name'] or f'Egg{s["number"]}') for s in species}

    def nm(n):
        return f'{name.get(n, "?")}({n})'

    table = {}
    lines = {}
    for n in order:
        ctx = Ctx(n)
        table[n] = run(stmts, [], ctx)
        lines[n] = min(ctx.lines) if ctx.lines else None

    # validation: target number range and stage
    issues = []
    for n, t in table.items():
        ts = []
        targets(t, ts)
        for to in ts:
            if not (0 <= to < len(species)):
                issues.append(f'{nm(n)} -> {to}: number out of range')
            elif stage[to] != stage[n] + 1:
                issues.append(f'{nm(n)} [stage {stage[n]}] -> {nm(to)} [stage {stage[to]}]')
        if t == STAY:
            issues.append(f'{nm(n)}: never evolves')

    # Kotlin
    rel = 'analysis/tools/extract_evolution.py'
    out = []
    out.append('// Auto-generated file — do not edit by hand.')
    out.append(f'// Generate: python -I {rel} <DigimonService.java> assets/species.json <this file> analysis/evolution_table.md')
    out.append('// Source: DigimonService.evolution(short number) (jadx, :3239-5756). Interpreter is Evolution.kt.')
    out.append('package digi.core')
    out.append('')
    out.append('import digi.core.EvoCond.*')
    out.append('import digi.core.EvoNode.*')
    out.append('')
    out.append(f'/** Current species number -> evolution decision tree ({len(table)} species) */')
    out.append('internal val EVOLUTION_TABLE: Map<Int, EvoNode> = buildMap {')
    # split into chunks to avoid the JVM method size limit
    chunks = [order[i:i + 40] for i in range(0, len(order), 40)]
    for ci in range(len(chunks)):
        out.append(f'    evolutionPart{ci}()')
    out.append('}')
    for ci, chunk in enumerate(chunks):
        out.append('')
        out.append(f'private fun MutableMap<Int, EvoNode>.evolutionPart{ci}() {{')
        for n in chunk:
            out.append(f'    // {name[n]} (original DigimonService:{lines[n]})')
            out.append(f'    put({n}, {kt_node(table[n], 1)})')
        out.append('}')
    open(kt_out, 'w', encoding='utf-8', newline='\n').write('\n'.join(out) + '\n')

    # Markdown
    md = []
    md.append('# Evolution table (extracted from original DigimonService.evolution)')
    md.append('')
    md.append(f'Auto-generated: `python -I {rel} ...` — do not edit by hand. {len(table)} species.')
    md.append('')
    md.append('Helper function rules (original :5757-5830):')
    md.append(f'- **rookieEvo(a,b,c)** (In-Training II -> Rookie): lucemon flag -> {nm(233)}, impmon flag -> {nm(194)}, '
              'otherwise care mistakes 0-2 -> a / 3-5 -> b / 6+ -> c')
    md.append('- **champEvo(a,b,c,d)**: training≥25 ? (mistakes≤3 ? a : b) : (mistakes≤3 ? c : d)')
    md.append('- **perfectEvo(a,b,c,d)**: battles≥40 ? (mistakes≤3 ? a : b) : (mistakes≤3 ? c : d)')
    md.append('- **ultiEvo(a,b,c,d)**: battles≥80 ? (mistakes≤2 ? a : b) : (mistakes≤2 ? c : d)')
    md.append('- **advanceEvo**: battles<30 or already judged (cantEvo) -> fail (not consumed). Otherwise deathCount=15, cantEvo=true, then '
              'success if rand(100) < winRateBonus+digitama+pendulum10')
    md.append('- **ultEvo**: cantEvo -> fail. Otherwise cantEvo=true, deathCount=15, then battles≥100 AND mistakes≤1')
    md.append('- Conditions are checked top to bottom (advanceEvo is rolled only once). `pastEvo[k]` = species at stage k '
              '(pastEvo[0] = egg number). pastEvo comparison rows of the same species are else-if alternatives.')
    md.append('- If advanceEvo fails or is unavailable (<30 battles / already judged), no evolution occurs — those rows are omitted. '
              'A "pastEvo[k]=other" row applies when none of the branches match.')
    md.append('- [n] next to a species is its stage in species.json (7-10 are special stages).')
    md.append('')
    md.append('| Current (stage) | Condition | Evolves to (stage) |')
    md.append('|---|---|---|')
    for n in sorted(table):
        rows = []
        md_rows(table[n], [], nm, rows)
        for i, (cond, to) in enumerate(rows):
            left = f'{nm(n)} [{stage[n]}]' if i == 0 else ''
            right = f'{nm(to)} [{stage[to]}]' if to is not None else '— (no evolution)'
            md.append(f'| {left} | {cond} | {right} |')
    md.append('')
    md.append('## Rookies that differ from the fan chart structure')
    md.append('')
    md.append('The chart (DigiChart_HD.png) draws one row each per Rookie: Champion A-D -> Ultimate A-D -> Mega A-D '
              '(meaning every Champion from the same Rookie has the same Ultimate candidates). '
              'Below are Rookies where the code does not match this structure (assuming advanceEvo succeeds). Unlisted Rookies match.')
    md.append('')
    cc = chart_check(table, stage, nm)
    md.extend(cc if cc else ['- None'])
    md.append('')
    md.append('## Validation notes (targets whose stage is not +1, etc.)')
    md.append('')
    for s in issues:
        md.append(f'- {s}')
    if dup:
        md.append(f'- Same number branch appears more than once (only the first is effective): {dup}')
    open(md_out, 'w', encoding='utf-8', newline='\n').write('\n'.join(md) + '\n')

    print(f'{len(table)} species, {len(issues)} validation notes, duplicates {dup}')
    for s in issues:
        print('  ', s)


if __name__ == '__main__':
    sys.setrecursionlimit(20000)
    if len(sys.argv) != 5:
        print(__doc__)
        sys.exit(2)
    main(*sys.argv[1:])
