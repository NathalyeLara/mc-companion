param([string]$Base, [string]$Out)

$groups = [ordered]@{
    'Primeiro encontro'         = @('first_meeting')
    'Comida'                    = @('food', 'food_bad', 'food_full', 'hungry', 'starving')
    'Presentes'                 = @('gift_liked', 'gift_disliked', 'gift_neutral', 'gift_refused')
    'Humor'                     = @('mood_afraid', 'mood_anxious', 'mood_attached', 'mood_bored', 'mood_curious', 'mood_distant', 'mood_downcast', 'mood_happy', 'mood_irritated')
    'Ciclo do Jester'           = @('jester_summon', 'jester_summon_bell', 'jester_bell', 'jester_death', 'jester_return')
    'Eventos'                   = @('player_attack', 'mob_attack', 'player_death', 'ignored', 'stared_at', 'neutral')
    'Preferência'               = @('favourite_eaten', 'favourite_missing')
    'Exploração (sem IA)'       = @('biome_first', 'biome_return', 'structure_first', 'structure_return', 'village')
    'Armas'                     = @('weapon_sword', 'weapon_bow')
}

function Read-Pool($path) { Get-Content $path -Raw -Encoding UTF8 | ConvertFrom-Json }
function Add-List($sb, $items) {
    foreach ($l in @($items)) { [void]$sb.AppendLine("- $l") }
}

$sb = New-Object System.Text.StringBuilder
[void]$sb.AppendLine('# Falas — Debochado (padrão)')
[void]$sb.AppendLine()
[void]$sb.AppendLine('Todas as falas locais atuais do Jester, em en_us, tiradas de `src/main/resources/data/companion/speech/` e `qna/`.')
[void]$sb.AppendLine('Base para escrever as outras personalidades: copie este arquivo como `falas-<personalidade>.md` e reescreva as falas, mantendo os títulos das pools.')
[void]$sb.AppendLine()
[void]$sb.AppendLine('Regras: mantenha `{name}` e `{item}` onde aparecem; no Q&A mantenha os 4 tiers (low/mid/high/max) e as seções de chain. O texto em citação (>) é o comentário original da pool, explicando quando ela toca — não é fala.')
[void]$sb.AppendLine()
[void]$sb.AppendLine('---')
[void]$sb.AppendLine()
[void]$sb.AppendLine('## Falas do mundo (`speech/`)')
[void]$sb.AppendLine()

$seen = @{}
foreach ($g in $groups.Keys) {
    [void]$sb.AppendLine("### $g")
    [void]$sb.AppendLine()
    foreach ($name in $groups[$g]) {
        $seen[$name] = $true
        $d = Read-Pool (Join-Path $Base "speech\$name.json")
        [void]$sb.AppendLine("#### ``$name``")
        [void]$sb.AppendLine()
        if ($d.comment) { [void]$sb.AppendLine("> $($d.comment)"); [void]$sb.AppendLine() }
        Add-List $sb $d.lines
        [void]$sb.AppendLine()
    }
}
$missing = Get-ChildItem (Join-Path $Base 'speech\*.json') | Where-Object { -not $seen[$_.BaseName] }
if ($missing) { throw "Pools sem grupo: $($missing.BaseName -join ', ')" }

[void]$sb.AppendLine('---')
[void]$sb.AppendLine()
[void]$sb.AppendLine('## Perguntas e respostas (`qna/`)')
[void]$sb.AppendLine()
[void]$sb.AppendLine('Tiers por nível de bond. `chain` são as falas para quando o jogador repete a mesma pergunta em sequência; `chain_high_bond` é anexada depois da chain com bond alto (high e max), e `chain_max_bond` depois dela só no bond máximo.')
[void]$sb.AppendLine()

foreach ($f in Get-ChildItem (Join-Path $Base 'qna\*.json') | Sort-Object Name) {
    $d = Read-Pool $f.FullName
    [void]$sb.AppendLine("### ``$($f.BaseName)``")
    [void]$sb.AppendLine()
    if ($d.comment) { [void]$sb.AppendLine("> $($d.comment)"); [void]$sb.AppendLine() }
    if ($d.tiers) {
        foreach ($t in 'low', 'mid', 'high', 'max') {
            [void]$sb.AppendLine("**$t**")
            [void]$sb.AppendLine()
            Add-List $sb $d.tiers.$t
            [void]$sb.AppendLine()
        }
    }
    $needsChain = @('good_boy','calm_down','thank_you','youre_funny','im_scared','do_something_cool')
    if (-not $d.chain -and $needsChain -contains $f.BaseName) {
        [void]$sb.AppendLine('**chain** — A ESCREVER: falas para quando o jogador repete esta opção em sequência (hoje cai no _generic)')
        [void]$sb.AppendLine()
        [void]$sb.AppendLine('- ')
        [void]$sb.AppendLine()
    }
    if ($d.chain) {
        [void]$sb.AppendLine('**chain**')
        [void]$sb.AppendLine()
        Add-List $sb $d.chain
        [void]$sb.AppendLine()
    }
    if ($d.chain_high_bond) {
        [void]$sb.AppendLine('**chain_high_bond**')
        [void]$sb.AppendLine()
        Add-List $sb $d.chain_high_bond
        [void]$sb.AppendLine()
    }
    if ($d.chain_max_bond) {
        [void]$sb.AppendLine('**chain_max_bond**')
        [void]$sb.AppendLine()
        Add-List $sb $d.chain_max_bond
        [void]$sb.AppendLine()
    }
}

New-Item -ItemType Directory -Force (Split-Path $Out) | Out-Null
[System.IO.File]::WriteAllText($Out, $sb.ToString(), (New-Object System.Text.UTF8Encoding $false))
"ok: $Out"
