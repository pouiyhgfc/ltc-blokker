import re
OVERAL=r"porn(?!ic)|hentai|bokep|xnxx|xvideos|xhamster|youporn|redtube|spankbang|eporner|tnaflix|xxnx|vlxx|missav|jav(?:hd|most|db|lib|bus|sub|tube)|avgle|phim-?sex|phim-?xxx|clip-?sex|sexviet|viet-?sex|hindi-?sex|tamil-?sex|desi-?sex|arab-?sex|sex-?arab|indian-?sex|sex-?cam|live-?sex|sex-?chat|sexkontakt|sex-?video|videos?-?sex|sexfilm|seksfilm|onlyfans|nsfw|rule34|faphouse|cam4|camgirl|camsoda|chaturbate|stripchat|bongacams|blowjob|handjob|cumshot|creampie|gangbang|shemale|upskirt|voyeur|femdom|bigtits|buceta|novinha|putaria|gostosa|chudai|antarvasna|bhabhi|colmek|ngentot|memek|hotgirl|heovl|avtube|doujin|brazzers|bangbros|fapello|ebalovo|porevo|trahal|sikis(?!h)|turk-?ifsa|nudes(?![a-z])|escort-?(?:girl|bayan)|call-?girl"
LINKS=r"(?:^|[.\-0-9])(?:sex(?!am|t(?:a|e[nrt]|o|u|ing)|p(?:e|l|r|o)|ual|uel|ol|ed|cel|ch|wijz|agon|on(?![a-z])|and)|seks(?!u)|xxx(?!l|tent)|jav(?!a|el|v|er|ie|ni|ad|id|i(?![a-z]))|milfs?(?!o|ey|i|ay|ield|l)|erot(?:ik|ic|iek|ism)|hanime(?![a-z])|incest|pussy(?!cat|willow|hat)|yadong|91av|18av|av01)"
EIND=r"(?:(?<!e[sr]s)(?<!us)(?<!les)(?<!wes)(?<!es)(?<!uni)(?<!ni)(?<!bi)sex|xxx)(?=[.\-0-9]|$)"
R=re.compile("|".join((OVERAL,LINKS,EIND)))
def raak(h):
    # het laatste deel (.com) telt niet, .xxx .porn .sex .adult wel
    if re.search(r"\.(xxx|porn|sex|adult|sexy)$",h): return True
    return bool(R.search(h.rsplit('.',1)[0]))
