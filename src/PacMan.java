import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Random;

public class PacMan extends JPanel implements ActionListener, KeyListener {

    //inner class
    class Block{
        int x;
        int y;
        int width;
        int height;
        Image image;

        int startX;
        int startY;
        char direction = 'U';
        int velocityX = 0;
        int velocityY = 0;

        Block(Image image, int x, int y, int width, int height){
            this.image = image;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            startX = x;
            startY = y;
        }

        void updateDirection(char direction){//direction U, D, L, R
            char prevDirection = this.direction;
            this.direction = direction;
            updateVelocity();//once we update velocity first move in that direction
            //to check if there's a wall
            this.x += this.velocityX;
            this.y += this.velocityY;
            for(Block wall:walls){
                if(collision(this, wall)){
                    this.x -=  this.velocityX;
                    this.y -= this.velocityY;
                    this.direction = prevDirection;
                    updateVelocity();
                }
            }
        }

        void updateVelocity(){
            if (direction == 'U'){
                velocityX = 0;
                velocityY = -tileSize/4;
            }
            if (direction == 'D'){
                velocityX = 0;
                velocityY = tileSize/4;
            }
            if (direction == 'L') {
                velocityX = -tileSize/4;;
                velocityY = 0;
            }
            if (direction == 'R'){
                velocityX = tileSize/4;
                velocityY = 0;
            }
        }

        void reset(){
            this.x = this.startX;
            this.y = this.startY;
        }

    }

    private int rowCount = 21;
    private int columnCount = 19;
    private int tileSize = 32;
    private int boardWidth = columnCount * tileSize;
    private int boardHeight = rowCount * tileSize;

    private Image wallImage;
    private Image blueGhostImage;
    private Image orangeGhostImage;
    private Image pinkGhostImage;
    private Image redGhostImage;

    private Image pacmanUpImage;
    private Image pacmanDownImage;
    private Image pacmanLeftImage;
    private Image pacmanRightImage;

    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> ghosts;
    HashSet<Block> junctions = new HashSet<>();
    Block pacman;

    Timer gameLoop;
    char[] directions = {'U', 'D', 'L', 'R'};
    Random random = new Random();
    int score = 0;
    int lives = 3;
    boolean gameOver = false;

    //X = wall, O = skip, P = pac man, ' ' = food
    //Ghosts: b = blue, o = orange, p = pink, r = red
    // the map is a 19 x 21 grid, of 32x32 pixels
    //create more tile map and randomly choose from them.
    private String[] tileMap = {
            "XXXXXXX    XXXXXXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X                 X",
            "X XX X XXXXX X XX X",
            "X    X       X    X",
            "XXXX XXXX XXXX XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXrXX X XXXX",
            "O       bpo       O",
            "XXXX X XXXXX X XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXXXX X XXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X  X     P     X  X",
            "XX X X XXXXX X X XX",
            "X    X   X   X    X",
            "X XXXXXX X XXXXXX X",
            "X                 X",
            "XXXXXXX    XXXXXXXX"
    };


    PacMan(){
        this.setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.black);
        addKeyListener(this);
        setFocusable(true);
        //load images
        wallImage = new ImageIcon(getClass().getResource("./img/wall.png")).getImage();
        blueGhostImage = new ImageIcon(getClass().getResource("./img/blueGhost.png")).getImage();
        orangeGhostImage = new ImageIcon(getClass().getResource("./img/orangeGhost.png")).getImage();
        pinkGhostImage = new ImageIcon(getClass().getResource("./img/pinkGhost.png")).getImage();
        redGhostImage = new ImageIcon(getClass().getResource("./img/redGhost.png")).getImage();

        pacmanUpImage = new ImageIcon(getClass().getResource("./img/pacmanUp.png")).getImage();
        pacmanDownImage = new ImageIcon(getClass().getResource("./img/pacmanDown.png")).getImage();
        pacmanLeftImage = new ImageIcon(getClass().getResource("./img/pacmanLeft.png")).getImage();
        pacmanRightImage = new ImageIcon(getClass().getResource("./img/pacmanRight.png")).getImage();

        loadMap();

//        junctions(tileMap);
        System.out.println(junctions.size());
        for(Block junction : junctions){
            System.out.println("x: " + junction.x);
            System.out.println("y: " + junction.y);
        }

        //select random direction for each ghost
        for (Block ghost : ghosts){
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }

        gameLoop = new Timer(50, this);
        gameLoop.start();

    }

    public void loadMap(){
        walls = new HashSet <>();
        foods = new HashSet<>();
        ghosts = new HashSet<>();

        //We draw the map on the panel using the blueprint of the tileMap
        for (int r = 0; r < rowCount; r++ ){
            for (int c=0; c<columnCount; c++){
                String row = tileMap[r];
//                System.out.println(row.length());
//                System.out.println(row);

                char tileMapChar = row.charAt(c);

                //initiate the coordinate for each tile
                int x = c*tileSize;
                int y = r*tileSize;

                //create each tile with its corresponding co-ord. according to the tileMap blueprint
                if(tileMapChar == 'X'){ //block wall
                    Block wall = new Block(wallImage, x, y, tileSize, tileSize);
                    walls.add(wall);
                }else if (tileMapChar == 'b'){//blue ghost
                    Block ghost = new Block(blueGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                }else if (tileMapChar == 'o'){//orange ghost
                    Block ghost = new Block(orangeGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                }else if (tileMapChar == 'p'){//pink ghost
                    Block ghost = new Block(pinkGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                }else if (tileMapChar == 'r'){//pink ghost
                    Block ghost = new Block(redGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                }else if(tileMapChar == 'P'){//pacman
//                    pacman = new Block(pacmanRightImage, x+2, y+2, tileSize-2, tileSize-2);
                      pacman = new Block(pacmanRightImage, x, y, tileSize, tileSize);

                }
                else if (tileMapChar == ' '){//food
                    Block food = new Block(null, x+14, y+14, 4, 4);
                    foods.add(food);
                    if (isJunction(tileMap, tileMapChar, r, c)){
                        Block junction = new Block(null, x, y, tileSize, tileSize) ;
                        junctions.add(junction);
                    }
                }

            }
        }
    }

    boolean isJunction(String[] map, char tile, int row, int column){
        String currentRow = map[row];
        int satisfy = 0;

        if(row == 0 || row==rowCount-1){ //check if we're at the first or last row and skip
            //do nothing, go to next row.
            return false;
        }else if (column == 0 || column ==columnCount-1){ //check if we're at the first or last column and skip
            return false;
        }

        char prevTileOnRow = currentRow.charAt(column-1);
        char nextTileOnRow = currentRow.charAt(column+1);

        String prevRow = tileMap[row-1];
        String nextRow = tileMap[row+1];
        if (prevTileOnRow == ' '){
            satisfy +=1;
        }if (nextTileOnRow == ' '){
            satisfy +=1;
        }if (prevRow.charAt(column) == ' '){
            satisfy +=1;
        }if (nextRow.charAt(column) == ' ') {
            satisfy += 1;
        }

        if(satisfy == 3 || satisfy == 4){
           return true;
        }else {
            return false;
        }
    }


    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g){
//        g.fillRoundRect(pacman.x, pacman.y, pacman.width, pacman.height, 20, 20);
        g.drawImage(pacman.image, pacman.x, pacman.y, pacman.width, pacman.height, null);


        for (Block wall : walls){
            g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
//            g.fillRect(wall.x, wall.y, wall.width, wall.height);

        }

//        g.setColor(Color.WHITE);
        for (Block ghost : ghosts){
            g.drawImage(ghost.image, ghost.x, ghost.y, ghost.width, ghost.height, null);
//            g.fillRect( ghost.x, ghost.y, ghost.width, ghost.height);

        }

        g.setColor(Color.orange);
        for (Block food: foods){
            g.fillRect(food.x, food.y, food.width, food.height);
        }

        //score
        g.setFont(new Font("Comic Sans Ms", Font.PLAIN, 18));
        if (gameOver){
            g.drawString("Game Over: " + String.valueOf(score), tileSize/2, tileSize/2);
        }else{
            g.drawString("x" + String.valueOf(lives)+ " Score: " +String.valueOf(score), tileSize/2, tileSize/2);
        }
    }

    void move(){
        pacman.x += pacman.velocityX;
        pacman.y += pacman.velocityY;

        //check for wall collision
        for(Block wall : walls){//basically if we move & collide with wall we subtract
            //... velocityX or velocityY (we go back)
            if (collision(pacman, wall)){
                pacman.x -= pacman.velocityX;
                pacman.y -= pacman.velocityY;
                break;
            }
        }

        //wrap pacman around the map if he exceeds its boundary
        if (pacman.x >= boardWidth && pacman.direction == 'R'){
            pacman.x = -8;

        }else if (pacman.x <= -32 && pacman.direction == 'L' ){
            pacman.x = boardWidth;
        }else if (pacman.y >= boardHeight && pacman.direction == 'D'){
            pacman.y = -8;

        }else if (pacman.y <= -32 && pacman.direction == 'U' ){
            pacman.y = boardHeight;
        }

        //check ghost collisions
        for(Block ghost : ghosts){
            //check if pacman collides with ghosts
            if(collision(ghost, pacman)){
                lives -= 1;
                if(lives == 0){
                    gameOver = true;
                    return;
                }
                resetPositions();
            }

//            if(ghost.y == tileSize*9 & ghost.direction != 'U' & ghost.direction != 'D'){
//                ghost.updateDirection('U'); // used initially in place of isJunction (worked only for specific map)
//            }
            ghost.x += ghost.velocityX;
            ghost.y += ghost.velocityY;
            for(Block wall : walls){
                //if ghost collides with wall or is at the ends of the map go back.
                if (collision(ghost, wall) || ghost.x == 0 || ghost.x + ghost.width >=boardWidth || ghost.y == 0 || ghost.y + ghost.height >= boardHeight){
                    ghost.x -= ghost.velocityX;
                    ghost.y -= ghost.velocityY;
                    char newDirection = directions[random.nextInt(4)];
                    ghost.updateDirection(newDirection);
                }
            }
          //check if ghost is at a cross or T junction and move in any of the avail dir.
          //another way is to capture T and cross junctions in the map and try to move whenever we're in such areas.
            for(Block junction : junctions){
                if (ghost.x == junction.x && ghost.y == junction.y){
                    char newDirection = directions[random.nextInt(4)];
                    ghost.updateDirection(newDirection);
                }
            }

//            //chase pacman if he's within range
//            if(ghost.direction == pacman.direction && ghost.y == pacman.y && (ghost.x - pacman.x) <= 64 && (ghost.x - pacman.x) >= 0 ){
//                ghost.direction = pacman.direction;
//            }else if(ghost.direction == pacman.direction && ghost.x == pacman.x && (ghost.y - pacman.y) <= 64 && (ghost.y - pacman.y) >= 0){
//                ghost.updateDirection(pacman.direction);
//            }
        }

        //check food collision
        Block foodEaten = null;
        for (Block food : foods){
            if(collision(pacman, food)){
                foodEaten = food;
                score += 10;
            }
        }
        foods.remove(foodEaten);

        if(foods.isEmpty()){
            loadMap();
            resetPositions();
        }
    }

    boolean collision(Block a, Block b){
        return  a.x < b.x + b.width && // a collides with right side of b; a is moving towards a from right to left
                a.x + a.width > b.x && // a collides with left side of b; a is moving towards b from left to right
                a.y < b.y + b.height && // a collides with bottom side of b
                a.y + a.height > b.y; // a collides with top side of b
    }

    public void resetPositions(){
        pacman.reset();
        pacman.velocityY = pacman.velocityX = 0;
        for (Block ghost : ghosts){
            ghost.reset();
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if(gameOver){
            gameLoop.stop();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {
//        System.out.println("KeyEvent: " + e.getKeyCode());
        if(e.getKeyCode() == KeyEvent.VK_UP){
            pacman.updateDirection('U');
        }
        else if(e.getKeyCode() == KeyEvent.VK_DOWN){
            pacman.updateDirection('D');
        }
        else if(e.getKeyCode() == KeyEvent.VK_LEFT){
            pacman.updateDirection('L');
        }
        else if(e.getKeyCode() == KeyEvent.VK_RIGHT){
            pacman.updateDirection('R');
        }

        if(gameOver && e.getKeyCode() == KeyEvent.VK_SPACE){
            loadMap();
            resetPositions();
            lives = 3;
            score = 0;
            gameOver = false;
            gameLoop.start();
        }

        if  (pacman.direction == 'U'){
            pacman.image = pacmanUpImage;
        }else if (pacman.direction == 'D') {
            pacman.image = pacmanDownImage;
        }else if (pacman.direction == 'L') {
            pacman.image = pacmanLeftImage;
        }else if (pacman.direction == 'R') {
            pacman.image = pacmanRightImage;
        }
    }

    //check if ghost is at a cross or T junction and move in any of the avail dir.
    //another way is to capture T and cross junctions in the map and try to move whenever we're in such areas.
//    for(Block wall : walls){//note that this iterates over all walls. if a wall is
//        //... far away from a ghost obviously ghost won't collide with it.
//        int TJunction = 0;
//        if (ghost.direction == 'U' || ghost.direction == 'D'){
//            //try move to right & see if we collide with a wall
//            ghost.x += 1;
//            if(!collision(ghost, wall)){
//                TJunction +=1;
//            }
//            //try move left & see if we collide with a food
//            ghost.x -= 2;
//            if(!collision(ghost, wall)){
////                        System.out.println(collision(ghost,wall));
//                TJunction +=1;
//            }
//            ghost.x +=1; //return back to original position
//        }
//        else if (ghost.direction == 'L' || ghost.direction == 'R'){
//            //try move to right & see if we collide with a food
//            ghost.y += 1;
//            if(!collision(ghost, wall)){
//                TJunction +=1;
//            }
//            //try move left & see if we collide with a food
//            ghost.y -= 2;
//            if(!collision(ghost, wall)){
//                TJunction +=1;
//            }
//            ghost.y +=1; //return back to original position
//        }
//        if(TJunction == 2 && (ghost.direction == 'U' || ghost.direction == 'D')){
//            char[] subDirections = {'L', 'R'};
//            ghost.updateDirection(subDirections[random.nextInt(2)]);
//        }else if(TJunction == 2 && (ghost.direction == 'L' || ghost.direction == 'R')){
//            char[] subDirections = {'U', 'D'};
////                    System.out.println(TJunction);
//            ghost.updateDirection(subDirections[random.nextInt(2)]);
//        }
//    }

    public void junctions(String[] map) { //deprecated -> a prior version of isJunction()
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                String currentRow = tileMap[r];
                char currentTileOnRow = currentRow.charAt(c);
                int satisfy = 0; // must be at least 3 and at most 4. Checks the condition for true

                //initiate the coordinate for each junction
                int x = c * tileSize;
                int y = r * tileSize;

                //check if we're at the first or last row and skip.
                if (r == 0 || r == rowCount - 1) {
                    //do nothing, go to next row.
                    break;
                } else if (c == 0 || c == columnCount - 1) { //check if we're at the first or last column and skip
                    //we do nothing
                } else if (currentTileOnRow == ' ') { // every other tile block in between, that is a space (i.e ' ')
                    char prevTileOnRow = currentRow.charAt(c - 1);
                    char nextTileOnRow = currentRow.charAt(c + 1);

                    String prevRow = tileMap[r - 1];
                    String nextRow = tileMap[r + 1];

//                    System.out.println("row: " + r);
//                    System.out.println(prevRow);
//                    System.out.println(currentRow);
//                    System.out.println(nextRow);
//
//                    System.out.println("column: " + c);
//                    System.out.println("previous: " + prevTileOnRow);
//                    System.out.println("next: " + nextTileOnRow);

                    if (prevTileOnRow == ' ') {
                        satisfy += 1;
                    }
                    if (nextTileOnRow == ' ') {
                        satisfy += 1;
                    }
                    if (prevRow.charAt(c) == ' ') {
                        System.out.println(prevRow.charAt(c));
                        satisfy += 1;
                    }
                    if (nextRow.charAt(c) == ' ') {
                        satisfy += 1;
                    }

                }
                if (satisfy == 3 || satisfy == 4) {
                    Block junction = new Block(null, x, y, tileSize, tileSize);
                    junctions.add(junction);
                }


            }
        }
    }

}
