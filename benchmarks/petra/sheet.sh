set -e
sheet(){
 ffmpeg -loglevel error -y -i "$1.png" -i "$2.png" -i "$3.png" -filter_complex "hstack=inputs=3,pad=1920:732:0:0:color=0x141421,drawtext=fontfile=/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf:text='$4':fontsize=29:x=50:y=669:fontcolor=0xCAC4F4,drawtext=fontfile=/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf:text='$5':fontsize=29:x=690:y=669:fontcolor=white,drawtext=fontfile=/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf:text='$6':fontsize=29:x=1330:y=669:fontcolor=0x8EE8FE" -frames:v 1 "$7.png"
}
sheet baseline idle reserve "01   /   Original     1,700" "02   /   Obsidian     9,500" "03   /   Reserve     3,796" comparison
sheet idle attack stagger '01   /   Idle' '02   /   Attack' '03   /   Stagger' poses
