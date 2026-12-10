package com.yabo.util;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class CollectionUtil {
	public static <T> int indexOf(List<T> arr, T obj) {
		for(int i=0; i<arr.size(); i++) {
			if(arr.get(i).equals(obj)) {
				return i;
			}
		}
		return -1;
	}
	
	/**
	 * 集合根据指定元素去重
	 * @param <T>
	 * @param <T>
	 * @param collections
	 * @param elementName
	 * @return
	 */
	public static <T> Collection<T> removeDuplicateElement(Collection<T> collections, String fieldName){
		return collections.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(()->new TreeSet<T>(new Comparator<T>() {
			@Override
			public int compare(T o1, T o2) {
				return ((String) getFieldValueByFieldName(o1, fieldName)).compareTo(getFieldValueByFieldName(o2, fieldName));
			}
		})), ArrayList::new));
	}
	
	/**
	 * 根据对象属性名获取对象属性的值
	 * @param <T>
	 * @param object
	 * @param fieldName
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static <T> T getFieldValueByFieldName(Object object, String fieldName) {
		Field field;
		try {
			field = object.getClass().getDeclaredField(fieldName);
			field.setAccessible(true);
			return (T) field.get(object);
		} catch (NoSuchFieldException e) {
			e.printStackTrace();
		} catch (SecurityException e) {
			e.printStackTrace();
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		}
		return null;
	}
}
