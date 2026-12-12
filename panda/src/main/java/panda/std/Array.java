package panda.std;

import panda.utilities.ArrayUtils;

public final class Array<T> {

    private final T[] array;

    @SuppressWarnings("unchecked")
    public Array(int size) {
        this.array = (T[]) new Object[size];
    }

    public Array(T[] array) {
        this.array = array;
    }

    public Option<T> get(int index) {
        return ArrayUtils.get(array, index);
    }

    public void set(int index, T value) {
        array[index] = value;
    }

    public int size() {
        return array.length;
    }

    public T[] getJavaArray() {
        return array;
    }

}
