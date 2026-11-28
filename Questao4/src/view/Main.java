import model.ArmazenadorNumeros;
import model.Menu;

void main(String[] args) {
    new Menu(new ArmazenadorNumeros(5)).executar();
}

