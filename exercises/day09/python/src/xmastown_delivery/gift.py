class Gift:

    def __init__(self, id: str, name: str, weight_in_grams: int, digital: bool):
        self._id = id
        self._name = name
        self._weight_in_grams = weight_in_grams
        self._digital = digital

    def get_id(self) -> str:
        return self._id

    def set_id(self, id: str) -> None:
        self._id = id

    def get_name(self) -> str:
        return self._name

    def set_name(self, name: str) -> None:
        self._name = name

    def get_weight_in_grams(self) -> int:
        return self._weight_in_grams

    def set_weight_in_grams(self, weight_in_grams: int) -> None:
        self._weight_in_grams = weight_in_grams

    def is_digital(self) -> bool:
        return self._digital

    def set_digital(self, digital: bool) -> None:
        self._digital = digital

    def __eq__(self, other):
        if self is other:
            return True
        if not isinstance(other, Gift):
            return False
        return (self._weight_in_grams == other._weight_in_grams and self._digital == other._digital
                and self._id == other._id and self._name == other._name)

    def __hash__(self):
        return hash((self._id, self._name, self._weight_in_grams, self._digital))

    def __repr__(self):
        return ("Gift{id='" + self._id + "', name='" + self._name + "', weightInGrams=" + str(self._weight_in_grams)
                + ", digital=" + str(self._digital) + "}")
