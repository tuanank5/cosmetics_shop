function Get-BeautyShopTeamSeedServer([string] $Database, [string] $User, [int] $Port) {
    if (!$IsLinux -or !(Test-Path -LiteralPath '/.dockerenv') -or $Port -ne 3306 -or
        $Database -cnotmatch '^beautyshop_demo_team(?:_[a-z0-9]+)?$' -or $Database -cne $env:TEAM_DB_NAME -or
        $User -cnotmatch '^beautyshop_team_[a-z0-9_]+$' -or $User -cne $env:TEAM_DB_USER) {
        throw 'Docker seed requires the team container, a beautyshop_demo_team[_suffix] schema, and a beautyshop_team_* app user.'
    }
    return 'mariadb'
}
